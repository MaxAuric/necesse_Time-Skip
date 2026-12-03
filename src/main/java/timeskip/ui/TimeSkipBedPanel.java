package timeskip.ui;

import necesse.engine.localization.Localization;
import necesse.engine.network.client.Client;
import necesse.engine.window.GameWindow;
import necesse.engine.world.WorldEntity;
import necesse.gfx.forms.components.FormComponentList;
import necesse.gfx.forms.components.FormInputSize;
import necesse.gfx.forms.components.FormTextButton;
import necesse.gfx.forms.presets.containerComponent.SleepContainerForm;
import necesse.gfx.ui.ButtonColor;
import timeskip.TimeSkipManager;
import timeskip.TimeSkipMode;
import timeskip.packets.PacketRequestTimeSkip;

/**
 * Option 2 homogeneous borderless button stack placed directly above Necesse's
 * native Wake Up / Set Spawn buttons inside SleepContainerForm.
 * No background box or extra section headers; quick buttons show detailed tooltips
 * with the exact wake-up hour and gameplay purpose.
 */
public class TimeSkipBedPanel extends FormComponentList {

    private static final int TOTAL_WIDTH = 336;
    private static final int BTN_HEIGHT = 24;
    private static final int ROW_GAP = 4;
    private static final int COL_GAP = 6;
    private static final int STEP_BTN_W = 34;

    private final Client client;
    private final FormTextButton workBtn;
    private final FormTextButton nightBtn;
    private final FormTextButton hourMinusBtn;
    private final FormTextButton manualSkipBtn;
    private final FormTextButton hourPlusBtn;
    private final FormTextButton daysMinusBtn;
    private final FormTextButton daysSkipBtn;
    private final FormTextButton daysPlusBtn;
    private final FormTextButton freeBtn;

    private int selectedHour = 12;
    private int selectedDays = 1;

    public TimeSkipBedPanel(Client client) {
        this.client = client;

        if (client != null && client.worldEntity != null) {
            this.selectedHour = (client.worldEntity.getDayTimeHour() + 1) % 24;
        }

        int halfWidth = (TOTAL_WIDTH - COL_GAP) / 2;
        int actionBtnW = TOTAL_WIDTH - (STEP_BTN_W * 2) - (COL_GAP * 2);

        String workTimeStr = formatDayTimeSeconds(client, 0);
        String nightTimeStr = formatNightStartTime(client);

        // Row 1: Work Hour (left) & Nightfall (right) — clean text, informative tooltips
        this.workBtn = addComponent(new FormTextButton(
                Localization.translate("timeskip", "workhour"),
                Localization.translate("timeskip", "workhourtip", "time", workTimeStr),
                0,
                0,
                halfWidth,
                FormInputSize.SIZE_24,
                ButtonColor.GREEN
        ));
        this.workBtn.onClicked(e -> sendRequest(TimeSkipMode.WORK_HOUR, 0));

        this.nightBtn = addComponent(new FormTextButton(
                Localization.translate("timeskip", "nighthour"),
                Localization.translate("timeskip", "nighthourtip", "time", nightTimeStr),
                0,
                0,
                halfWidth,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        this.nightBtn.onClicked(e -> sendRequest(TimeSkipMode.NIGHT_HOUR, 0));

        // Row 2: Manual Hour
        this.hourMinusBtn = addComponent(new FormTextButton(
                "-", 0, 0, STEP_BTN_W, FormInputSize.SIZE_24, ButtonColor.BASE
        ));
        this.hourMinusBtn.onClicked(e -> {
            selectedHour = (selectedHour + 23) % 24;
            updateDynamicLabels();
        });

        this.manualSkipBtn = addComponent(new FormTextButton(
                formatManualButton(), 0, 0, actionBtnW, FormInputSize.SIZE_24, ButtonColor.BASE
        ));
        this.manualSkipBtn.onClicked(e -> sendRequest(TimeSkipMode.MANUAL_HOUR, selectedHour));

        this.hourPlusBtn = addComponent(new FormTextButton(
                "+", 0, 0, STEP_BTN_W, FormInputSize.SIZE_24, ButtonColor.BASE
        ));
        this.hourPlusBtn.onClicked(e -> {
            selectedHour = (selectedHour + 1) % 24;
            updateDynamicLabels();
        });

        // Row 3: Skip Days (1 - 7)
        this.daysMinusBtn = addComponent(new FormTextButton(
                "-", 0, 0, STEP_BTN_W, FormInputSize.SIZE_24, ButtonColor.BASE
        ));
        this.daysMinusBtn.onClicked(e -> {
            if (selectedDays > TimeSkipManager.MIN_SKIP_DAYS) {
                selectedDays--;
                updateDynamicLabels();
            }
        });

        this.daysSkipBtn = addComponent(new FormTextButton(
                formatDaysButton(), 0, 0, actionBtnW, FormInputSize.SIZE_24, ButtonColor.BASE
        ));
        this.daysSkipBtn.onClicked(e -> sendRequest(TimeSkipMode.SKIP_DAYS, selectedDays));

        this.daysPlusBtn = addComponent(new FormTextButton(
                "+", 0, 0, STEP_BTN_W, FormInputSize.SIZE_24, ButtonColor.BASE
        ));
        this.daysPlusBtn.onClicked(e -> {
            if (selectedDays < TimeSkipManager.MAX_SKIP_DAYS) {
                selectedDays++;
                updateDynamicLabels();
            }
        });

        // Row 4: Vanilla Free Sleep (x20)
        this.freeBtn = addComponent(new FormTextButton(
                Localization.translate("timeskip", "freesleep"),
                0,
                0,
                TOTAL_WIDTH,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        this.freeBtn.onClicked(e -> sendRequest(TimeSkipMode.FREE_SLEEP, 0));
    }

    private static String formatNightStartTime(Client client) {
        if (client == null || client.worldEntity == null) {
            return "20:00";
        }
        WorldEntity we = client.worldEntity;
        int nightSec = we.getDayDuration() + we.getDayToNightDuration();
        return formatDayTimeSeconds(client, nightSec);
    }

    private static String formatDayTimeSeconds(Client client, int dayTimeSec) {
        if (client == null || client.worldEntity == null) {
            return dayTimeSec == 0 ? "08:00" : "20:00";
        }
        WorldEntity we = client.worldEntity;
        int maxSec = Math.max(1, we.getDayTimeMax());
        // Derive hour offset cleanly using current hourFloat vs dayTimePercent
        float currentPercent = we.getDayTimePercent();
        float currentHourFloat = we.getDayTimeHourFloat();
        float offsetHours = currentHourFloat - (currentPercent * 24.0f);
        float targetPercent = ((float) (dayTimeSec % maxSec)) / (float) maxSec;
        float targetHourFloat = (targetPercent * 24.0f + offsetHours) % 24.0f;
        if (targetHourFloat < 0f) {
            targetHourFloat += 24.0f;
        }
        int h = (int) Math.floor(targetHourFloat) % 24;
        int m = (int) Math.floor((targetHourFloat - Math.floor(targetHourFloat)) * 60.0f) % 60;
        return String.format("%02d:%02d", h, m);
    }

    private void sendRequest(TimeSkipMode mode, int param) {
        if (client != null && client.network != null) {
            client.network.sendPacket(new PacketRequestTimeSkip(mode, param));
        }
    }

    private void updateDynamicLabels() {
        manualSkipBtn.setText(formatManualButton());
        daysSkipBtn.setText(formatDaysButton());
    }

    private String formatManualButton() {
        String hourStr = String.format("%02d", selectedHour);
        return Localization.translate("timeskip", "skiptohour", "hour", hourStr);
    }

    private String formatDaysButton() {
        return Localization.translate("timeskip", "skipdays", "days", String.valueOf(selectedDays));
    }

    public int getTotalHeight() {
        return (BTN_HEIGHT * 4) + (ROW_GAP * 3);
    }

    public void updatePosition(SleepContainerForm sleepForm, GameWindow window) {
        if (window == null) {
            return;
        }
        int hudW = window.getHudWidth();
        int hudH = window.getHudHeight();

        int halfWidth = (TOTAL_WIDTH - COL_GAP) / 2;
        int wakeH = (sleepForm != null && sleepForm.wakeUpButtonForm != null) ? sleepForm.wakeUpButtonForm.getHeight() : 40;
        int spawnH = (sleepForm != null && sleepForm.spawnButtonForm != null) ? sleepForm.spawnButtonForm.getHeight() : 40;
        int spacing = (sleepForm != null && sleepForm.getInterfaceStyle() != null)
                ? sleepForm.getInterfaceStyle().formSpacing : 6;

        int stackH = getTotalHeight();
        int totalBlockBelowPlayer = stackH + 8 + wakeH + spacing + spawnH;

        int startX = (hudW - TOTAL_WIDTH) / 2;
        int preferredStartY = (hudH / 2) + 28;
        int maxStartY = hudH - totalBlockBelowPlayer - 12;
        int startY = Math.max(12, Math.min(preferredStartY, maxStartY));

        // Row 1: Quick buttons
        int row1Y = startY;
        workBtn.setPosition(startX, row1Y);
        nightBtn.setPosition(startX + halfWidth + COL_GAP, row1Y);

        // Row 2: Manual Hour
        int row2Y = row1Y + BTN_HEIGHT + ROW_GAP;
        hourMinusBtn.setPosition(startX, row2Y);
        manualSkipBtn.setPosition(startX + STEP_BTN_W + COL_GAP, row2Y);
        hourPlusBtn.setPosition(startX + TOTAL_WIDTH - STEP_BTN_W, row2Y);

        // Row 3: Skip Days
        int row3Y = row2Y + BTN_HEIGHT + ROW_GAP;
        daysMinusBtn.setPosition(startX, row3Y);
        daysSkipBtn.setPosition(startX + STEP_BTN_W + COL_GAP, row3Y);
        daysPlusBtn.setPosition(startX + TOTAL_WIDTH - STEP_BTN_W, row3Y);

        // Row 4: Free Sleep
        int row4Y = row3Y + BTN_HEIGHT + ROW_GAP;
        freeBtn.setPosition(startX, row4Y);

        // Shift native Wake Up and Set Spawn buttons cleanly below our stack
        if (sleepForm != null && sleepForm.wakeUpButtonForm != null) {
            int wakeCenterY = row4Y + BTN_HEIGHT + 8 + (wakeH / 2);
            sleepForm.wakeUpButtonForm.setPosMiddle(hudW / 2, wakeCenterY);

            if (sleepForm.spawnButtonForm != null) {
                int spawnCenterY = wakeCenterY + (wakeH / 2) + spacing + (spawnH / 2);
                sleepForm.spawnButtonForm.setPosMiddle(hudW / 2, spawnCenterY);
            }
        }
    }
}
