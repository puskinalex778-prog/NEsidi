import vibrator from '@system.vibrator';
import router from '@system.router';

const ITEMS = [
    { title: 'Повороты головы', hint: 'Плавно влево и вправо', sec: 45 },
    { title: 'Наклон головы', hint: 'Ухо к плечу без усилия', sec: 45 },
    { title: 'Круги плечами', hint: 'Назад и вперёд', sec: 50 },
    { title: 'Раскрытие груди', hint: 'Сведите лопатки мягко', sec: 60 },
    { title: 'Круги кистями', hint: 'В обе стороны спокойно', sec: 40 },
    { title: 'Потягивание стоя', hint: 'Руки вверх, дышите ровно', sec: 60 }
];
const PREVIEW_SEC = 4;

function pad2(n) {
    return n < 10 ? '0' + n : '' + n;
}

export default {
    data: {
        index: 0,
        remaining: 45,
        running: false,
        autoMode: false,
        previewing: false,
        finishedAll: false,
        timerId: null,
        deadlineMs: 0,
        stepText: '1 / 6',
        modeLabel: 'Начать комплекс',
        currentTitle: ITEMS[0].title,
        currentHint: ITEMS[0].hint,
        timeText: '00:45',
        actionLabel: 'Старт'
    },
    onInit() {
        this.loadManual(0);
    },
    onDestroy() {
        this.stopTimer();
    },
    loadManual(idx) {
        this.stopTimer();
        this.running = false;
        this.autoMode = false;
        this.previewing = false;
        this.finishedAll = false;
        this.index = idx;
        this.remaining = ITEMS[idx].sec;
        this.syncUi();
    },
    stopTimer() {
        if (this.timerId !== null) {
            clearInterval(this.timerId);
            this.timerId = null;
        }
    },
    onStartComplex() {
        vibrator.vibrate({ mode: 'short' });
        if (this.autoMode && !this.finishedAll) {
            this.loadManual(this.index);
            return;
        }
        this.autoMode = true;
        this.finishedAll = false;
        this.index = 0;
        this.beginPreview(0);
    },
    beginPreview(idx) {
        this.stopTimer();
        this.index = idx;
        this.previewing = true;
        this.running = true;
        this.remaining = PREVIEW_SEC;
        this.deadlineMs = Date.now() + PREVIEW_SEC * 1000;
        vibrator.vibrate({ mode: 'short' });
        this.syncUi();
        const self = this;
        this.timerId = setInterval(() => {
            const left = Math.max(0, Math.ceil((self.deadlineMs - Date.now()) / 1000));
            self.remaining = left;
            if (left === 0) {
                self.beginExerciseTick(idx);
                return;
            }
            self.syncUi();
        }, 500);
    },
    beginExerciseTick(idx) {
        this.stopTimer();
        this.index = idx;
        this.previewing = false;
        this.running = true;
        this.remaining = ITEMS[idx].sec;
        this.deadlineMs = Date.now() + this.remaining * 1000;
        vibrator.vibrate({ mode: 'short' });
        this.syncUi();
        this.runActiveLoop();
    },
    runActiveLoop() {
        this.stopTimer();
        const self = this;
        const half = Math.floor(ITEMS[this.index].sec / 2);
        let halfDone = this.remaining <= half;
        this.timerId = setInterval(() => {
            const left = Math.max(0, Math.ceil((self.deadlineMs - Date.now()) / 1000));
            self.remaining = left;
            if (!halfDone && left === half) {
                halfDone = true;
                vibrator.vibrate({ mode: 'short' });
            }
            if (left === 0) {
                self.stopTimer();
                vibrator.vibrate({ mode: 'long' });
                if (self.autoMode && self.index + 1 < ITEMS.length) {
                    self.beginPreview(self.index + 1);
                    return;
                }
                self.running = false;
                if (self.autoMode) {
                    self.finishedAll = true;
                }
            }
            self.syncUi();
        }, 500);
    },
    onToggle() {
        vibrator.vibrate({ mode: 'short' });
        if (this.finishedAll) {
            this.onStartComplex();
            return;
        }
        if (this.previewing) {
            this.beginExerciseTick(this.index);
            return;
        }
        if (this.running) {
            this.stopTimer();
            this.running = false;
        } else {
            if (this.remaining <= 0) {
                this.remaining = ITEMS[this.index].sec;
            }
            this.deadlineMs = Date.now() + this.remaining * 1000;
            this.running = true;
            this.runActiveLoop();
        }
        this.syncUi();
    },
    onPrev() {
        vibrator.vibrate({ mode: 'short' });
        const nextIdx = (this.index - 1 + ITEMS.length) % ITEMS.length;
        this.loadManual(nextIdx);
    },
    onNext() {
        vibrator.vibrate({ mode: 'short' });
        const nextIdx = (this.index + 1) % ITEMS.length;
        this.loadManual(nextIdx);
    },
    onBack() {
        this.stopTimer();
        router.back();
    },
    syncUi() {
        const item = ITEMS[this.index];
        const m = Math.floor(this.remaining / 60);
        const s = this.remaining % 60;
        this.stepText = (this.index + 1) + ' / ' + ITEMS.length;
        this.modeLabel = this.autoMode && !this.finishedAll ? 'Ручной режим' : 'Начать комплекс';

        if (this.finishedAll) {
            this.currentTitle = 'Комплекс завершён!';
            this.currentHint = 'Отличная разминка';
            this.timeText = 'Готово';
            this.actionLabel = 'Повторить';
        } else if (this.previewing) {
            this.currentTitle = item.title;
            this.currentHint = 'Приготовься: ' + item.hint;
            this.timeText = 'Показ · ' + pad2(s);
            this.actionLabel = 'Готов';
        } else {
            this.currentTitle = item.title;
            this.currentHint = item.hint;
            this.timeText = pad2(m) + ':' + pad2(s);
            this.actionLabel = this.running ? 'Пауза' : (this.remaining === 0 ? 'Ещё раз' : 'Старт');
        }
    }
};
