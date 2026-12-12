import vibrator from '@system.vibrator';
import storage from '@system.storage';
import router from '@system.router';

const PRESETS = [
    { work: 45, rest: 3 },
    { work: 25, rest: 2 },
    { work: 60, rest: 5 }
];

function todayKey() {
    const d = new Date();
    return d.getFullYear() + '-' + (d.getMonth() + 1) + '-' + d.getDate();
}

function pad2(n) {
    return n < 10 ? '0' + n : '' + n;
}

export default {
    data: {
        phase: 'IDLE', // IDLE | WORK | DUE | REST | READY
        presetIndex: 0,
        remainingSec: 45 * 60,
        breaksToday: 0,
        statusTitle: 'Готов к работе',
        timeText: '45:00',
        hintText: 'Ритм 45 / 3 мин',
        primaryLabel: 'Я сажусь работать',
        secondaryLabel: 'Ритм: 45м',
        timerId: null,
        deadlineMs: 0
    },
    onInit() {
        this.loadStats();
        this.syncUi();
    },
    onDestroy() {
        this.stopTick();
    },
    loadStats() {
        const self = this;
        storage.get({
            key: 'nesidi_watch_stats',
            success(val) {
                try {
                    const parsed = JSON.parse(val);
                    if (parsed.date === todayKey()) {
                        self.breaksToday = parsed.breaks || 0;
                    }
                    if (typeof parsed.preset === 'number' && PRESETS[parsed.preset]) {
                        self.presetIndex = parsed.preset;
                    }
                    if (self.phase === 'IDLE') {
                        self.remainingSec = PRESETS[self.presetIndex].work * 60;
                    }
                    self.syncUi();
                } catch (e) {}
            }
        });
    },
    saveStats() {
        storage.set({
            key: 'nesidi_watch_stats',
            value: JSON.stringify({
                date: todayKey(),
                breaks: this.breaksToday,
                preset: this.presetIndex
            })
        });
    },
    vibrateLong() {
        vibrator.vibrate({ mode: 'long' });
    },
    vibrateShort() {
        vibrator.vibrate({ mode: 'short' });
    },
    startTick() {
        this.stopTick();
        const self = this;
        this.timerId = setInterval(() => {
            const left = Math.max(0, Math.ceil((self.deadlineMs - Date.now()) / 1000));
            self.remainingSec = left;
            if (left === 0) {
                self.stopTick();
                self.vibrateLong();
                if (self.phase === 'WORK') {
                    self.phase = 'DUE';
                } else if (self.phase === 'REST') {
                    self.phase = 'READY';
                    self.breaksToday += 1;
                    self.saveStats();
                }
            }
            self.syncUi();
        }, 1000);
    },
    stopTick() {
        if (this.timerId !== null) {
            clearInterval(this.timerId);
            this.timerId = null;
        }
    },
    onPrimary() {
        this.vibrateShort();
        const p = PRESETS[this.presetIndex];
        if (this.phase === 'IDLE' || this.phase === 'READY') {
            this.phase = 'WORK';
            this.remainingSec = p.work * 60;
            this.deadlineMs = Date.now() + this.remainingSec * 1000;
            this.startTick();
        } else if (this.phase === 'WORK' || this.phase === 'DUE') {
            this.phase = 'REST';
            this.remainingSec = p.rest * 60;
            this.deadlineMs = Date.now() + this.remainingSec * 1000;
            this.startTick();
        } else if (this.phase === 'REST') {
            this.stopTick();
            this.breaksToday += 1;
            this.saveStats();
            this.phase = 'WORK';
            this.remainingSec = p.work * 60;
            this.deadlineMs = Date.now() + this.remainingSec * 1000;
            this.startTick();
        }
        this.syncUi();
    },
    onSecondary() {
        this.vibrateShort();
        if (this.phase === 'IDLE') {
            this.presetIndex = (this.presetIndex + 1) % PRESETS.length;
            this.remainingSec = PRESETS[this.presetIndex].work * 60;
            this.saveStats();
        } else if (this.phase === 'DUE') {
            this.phase = 'WORK';
            this.remainingSec = 5 * 60;
            this.deadlineMs = Date.now() + this.remainingSec * 1000;
            this.startTick();
        } else {
            this.stopTick();
            this.phase = 'IDLE';
            this.remainingSec = PRESETS[this.presetIndex].work * 60;
        }
        this.syncUi();
    },
    onOpenExercises() {
        this.vibrateShort();
        router.push({ uri: 'pages/exercises/exercises' });
    },
    syncUi() {
        const p = PRESETS[this.presetIndex];
        const m = Math.floor(this.remainingSec / 60);
        const s = this.remainingSec % 60;
        this.timeText = pad2(m) + ':' + pad2(s);

        if (this.phase === 'IDLE') {
            this.statusTitle = 'Рабочий ритм';
            this.hintText = 'Интервал ' + p.work + ' / ' + p.rest + ' мин';
            this.primaryLabel = 'Я сажусь работать';
            this.secondaryLabel = 'Ритм: ' + p.work + 'м';
        } else if (this.phase === 'WORK') {
            this.statusTitle = 'Работаем';
            this.hintText = 'До перерыва · пауза ' + p.rest + ' мин';
            this.primaryLabel = 'Начать перерыв';
            this.secondaryLabel = 'Стоп';
        } else if (this.phase === 'DUE') {
            this.statusTitle = 'Пора двигаться!';
            this.timeText = '00:00';
            this.hintText = 'Встань и разомнись';
            this.primaryLabel = 'Начать перерыв';
            this.secondaryLabel = '+5 минут';
        } else if (this.phase === 'REST') {
            this.statusTitle = 'Время разминки';
            this.hintText = 'Двигайся без боли';
            this.primaryLabel = 'Я снова работаю';
            this.secondaryLabel = 'Стоп';
        } else if (this.phase === 'READY') {
            this.statusTitle = 'Пауза завершена';
            this.timeText = '00:00';
            this.hintText = 'Готов вернуться к делам?';
            this.primaryLabel = 'Я снова работаю';
            this.secondaryLabel = 'Сброс';
        }
    }
};
