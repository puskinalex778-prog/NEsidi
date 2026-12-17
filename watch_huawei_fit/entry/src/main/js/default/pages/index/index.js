import vibrator from '@system.vibrator';
import storage from '@system.storage';
import router from '@system.router';

const STORAGE_KEY = 'nesidi_watch_state_v2';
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
        glanceText: 'Готов · 45:00',
        hintText: 'Ритм 45 / 3 мин',
        primaryLabel: 'Начать работу',
        secondaryLabel: 'Ритм: 45м',
        timerId: null,
        deadlineMs: 0
    },
    onInit() {
        this.loadState();
        this.syncUi();
    },
    onShow() {
        this.reconcileNow();
    },
    onDestroy() {
        this.stopTick();
    },
    loadState() {
        const self = this;
        storage.get({
            key: STORAGE_KEY,
            success(val) {
                if (!val) return;
                try {
                    const s = JSON.parse(val);
                    if (s.date === todayKey()) {
                        self.breaksToday = s.breaks || 0;
                    }
                    if (typeof s.preset === 'number' && PRESETS[s.preset]) {
                        self.presetIndex = s.preset;
                    }
                    if (s.phase && ['IDLE', 'WORK', 'DUE', 'REST', 'READY'].indexOf(s.phase) !== -1) {
                        self.phase = s.phase;
                    }
                    self.deadlineMs = typeof s.deadlineMs === 'number' ? s.deadlineMs : 0;
                    self.reconcileNow();
                } catch (e) {}
            }
        });
    },
    saveState() {
        storage.set({
            key: STORAGE_KEY,
            value: JSON.stringify({
                date: todayKey(),
                breaks: this.breaksToday,
                preset: this.presetIndex,
                phase: this.phase,
                deadlineMs: this.deadlineMs
            })
        });
    },
    reconcileNow() {
        const p = PRESETS[this.presetIndex];
        if (this.phase === 'WORK' || this.phase === 'REST') {
            const left = Math.max(0, Math.ceil((this.deadlineMs - Date.now()) / 1000));
            this.remainingSec = left;
            if (left === 0) {
                this.stopTick();
                this.vibrateLong();
                if (this.phase === 'WORK') {
                    this.phase = 'DUE';
                } else {
                    this.phase = 'READY';
                    this.breaksToday += 1;
                }
                this.deadlineMs = 0;
                this.saveState();
            } else {
                this.startTick();
            }
        } else if (this.phase === 'IDLE') {
            this.remainingSec = p.work * 60;
        } else {
            this.remainingSec = 0;
        }
        this.syncUi();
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
                }
                self.deadlineMs = 0;
                self.saveState();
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
            this.saveState();
            this.startTick();
        } else if (this.phase === 'WORK' || this.phase === 'DUE') {
            this.phase = 'REST';
            this.remainingSec = p.rest * 60;
            this.deadlineMs = Date.now() + this.remainingSec * 1000;
            this.saveState();
            this.startTick();
        } else if (this.phase === 'REST') {
            // Early exit does NOT count as a completed break
            this.stopTick();
            this.phase = 'IDLE';
            this.deadlineMs = 0;
            this.remainingSec = p.work * 60;
            this.saveState();
        }
        this.syncUi();
    },
    onSecondary() {
        this.vibrateShort();
        if (this.phase === 'IDLE') {
            this.presetIndex = (this.presetIndex + 1) % PRESETS.length;
            this.remainingSec = PRESETS[this.presetIndex].work * 60;
            this.saveState();
        } else if (this.phase === 'DUE') {
            this.phase = 'WORK';
            this.remainingSec = 5 * 60;
            this.deadlineMs = Date.now() + this.remainingSec * 1000;
            this.saveState();
            this.startTick();
        } else {
            this.stopTick();
            this.phase = 'IDLE';
            this.deadlineMs = 0;
            this.remainingSec = PRESETS[this.presetIndex].work * 60;
            this.saveState();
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
        const clock = pad2(m) + ':' + pad2(s);

        if (this.phase === 'IDLE') {
            this.glanceText = 'Готов · ' + clock;
            this.hintText = 'Ритм ' + p.work + ' / ' + p.rest + ' мин';
            this.primaryLabel = 'Начать работу';
            this.secondaryLabel = 'Ритм: ' + p.work + 'м';
        } else if (this.phase === 'WORK') {
            this.glanceText = 'Работа · ' + clock;
            this.hintText = 'Перерыв ' + p.rest + ' мин после сигнала';
            this.primaryLabel = 'Начать перерыв';
            this.secondaryLabel = 'Стоп';
        } else if (this.phase === 'DUE') {
            this.glanceText = 'Перерыв · 00:00';
            this.hintText = 'Пора встать и размяться';
            this.primaryLabel = 'Начать перерыв';
            this.secondaryLabel = '+5 минут';
        } else if (this.phase === 'REST') {
            this.glanceText = 'Перерыв · ' + clock;
            this.hintText = 'Засчитается по окончании';
            this.primaryLabel = 'Прервать паузу';
            this.secondaryLabel = 'Сброс';
        } else if (this.phase === 'READY') {
            this.glanceText = 'Пауза готова!';
            this.hintText = 'Перерыв засчитан';
            this.primaryLabel = 'Я снова работаю';
            this.secondaryLabel = 'Сброс';
        }
    }
};
