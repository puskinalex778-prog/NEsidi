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

function pad2(n) {
    return n < 10 ? '0' + n : '' + n;
}

export default {
    data: {
        index: 0,
        remaining: 45,
        running: false,
        timerId: null,
        deadlineMs: 0,
        stepText: '1 / 6',
        currentTitle: ITEMS[0].title,
        currentHint: ITEMS[0].hint,
        timeText: '00:45',
        actionLabel: 'Старт'
    },
    onInit() {
        this.loadExercise(0);
    },
    onDestroy() {
        this.stopTimer();
    },
    loadExercise(idx) {
        this.stopTimer();
        this.running = false;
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
    onToggle() {
        vibrator.vibrate({ mode: 'short' });
        if (this.running) {
            this.stopTimer();
            this.running = false;
        } else {
            if (this.remaining <= 0) {
                this.remaining = ITEMS[this.index].sec;
            }
            this.deadlineMs = Date.now() + this.remaining * 1000;
            this.running = true;
            const self = this;
            const half = Math.floor(ITEMS[this.index].sec / 2);
            let halfDone = false;
            this.timerId = setInterval(() => {
                const left = Math.max(0, Math.ceil((self.deadlineMs - Date.now()) / 1000));
                self.remaining = left;
                if (!halfDone && left === half) {
                    halfDone = true;
                    vibrator.vibrate({ mode: 'short' });
                }
                if (left === 0) {
                    self.stopTimer();
                    self.running = false;
                    vibrator.vibrate({ mode: 'long' });
                }
                self.syncUi();
            }, 1000);
        }
        this.syncUi();
    },
    onPrev() {
        vibrator.vibrate({ mode: 'short' });
        const nextIdx = (this.index - 1 + ITEMS.length) % ITEMS.length;
        this.loadExercise(nextIdx);
    },
    onNext() {
        vibrator.vibrate({ mode: 'short' });
        const nextIdx = (this.index + 1) % ITEMS.length;
        this.loadExercise(nextIdx);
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
        this.currentTitle = item.title;
        this.currentHint = item.hint;
        this.timeText = pad2(m) + ':' + pad2(s);
        this.actionLabel = this.running ? 'Пауза' : (this.remaining === 0 ? 'Ещё раз' : 'Старт');
    }
};
