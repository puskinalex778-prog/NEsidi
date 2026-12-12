# Компаньон «Не сиди» для Huawei Watch Fit 3 и Watch Fit 4

Готовый проект для **HarmonyOS Lite Wearable** (разрешение **480 × 408 px**, подходит для **Huawei Watch Fit 3** и **Huawei Watch Fit 4**).

## Возможности на часах
- **Таймер рабочего ритма:** `45 / 3 мин`, `25 / 2 мин`, `60 / 5 мин` (переключаются кнопкой `Ритм` до старта).
- **Виброотклик на запястье:** длинная вибрация по окончании работы или отдыха, отсрочка `+5 минут`, счётчик пауз за день.
- **Быстрая разминка:** 6 коротких упражнений (повороты головы, наклон головы, круги плечами, раскрытие груди, круги кистями, потягивание стоя) с таймером и вибрацией в середине и конце.

---

## Как собрать и отправить на часы (пошагово)

### 1. Подготовка на ПК
1. Скачайте и установите **Huawei DevEco Studio** с официального портала разработчиков Huawei (`developer.huawei.com`).
2. Войдите в DevEco Studio под своим аккаунтом **Huawei Developer**.
3. В настройках SDK DevEco Studio убедитесь, что установлен SDK для **Lite Wearable (API 5/6)**.
4. Создайте в DevEco Studio пустой проект **`[Lite] Empty Ability (JS)`** (или откройте эту папку `watch_huawei_fit` / перенесите папки `entry/src/main/*` в созданный проект DevEco Studio, если IDE попросит актуальный `build.gradle` / `hvigorfile`).

### 2. Добавление часов и подпись
1. На часах (**Watch Fit 3** или **Watch Fit 4**) откройте **Настройки → Для разработчиков** и включите **Отладку (HDC / Debug via Wi-Fi)** (также посмотрите **UDID** часов в сведениях или через *DevEco Assistant*).
2. В **AppGallery Connect** (раздел *Certificates, App IDs, and Profiles*) добавьте **UDID** ваших Watch Fit 3 и/или Watch Fit 4 в список тестовых устройств.
3. В DevEco Studio откройте **File → Project Structure → Signing Configs**, нажмите **Automatically generate signature** — IDE привяжет debug-подпись к вашему Huawei Developer аккаунту и UDID часов.

### 3. Сборка и установка на часы
- **Способ А (через DevEco Assistant на телефоне — самый надёжный для серии Fit):**
  1. В DevEco Studio выберите **Build → Build HAP(s) / APP(s) → Build HAPs**.
  2. Возьмите готовый подписанный файл `entry-default-signed.hap` (из `entry/build/outputs/default/`) и перекиньте его на Android-телефон.
  3. Убедитесь, что часы подключены к телефону в **Huawei Health**.
  4. Откройте приложение **DevEco Assistant** на телефоне, выберите `.hap` файл и нажмите **Install** — приложение установится на часы.
- **Способ Б (напрямую по Wi-Fi из DevEco Studio):**
  1. Подключите часы к той же Wi-Fi сети, что и ПК, и в *Для разработчиков* на часах включите отладку по Wi-Fi (запомните IP и порт).
  2. В DevEco Studio откройте **Tools → IP Connection**, введите IP:порт часов и нажмите **Run (▶)**.
