package timeskip.ui;

import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.localization.Localization;
import necesse.engine.network.client.Client;
import necesse.engine.window.GameWindow;
import necesse.engine.world.WorldEntity;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.forms.Form;
import necesse.gfx.forms.components.FormInputSize;
import necesse.gfx.forms.components.FormLabel;
import necesse.gfx.forms.components.FormTextButton;
import necesse.gfx.forms.presets.containerComponent.SleepContainerForm;
import necesse.gfx.gameFont.FontOptions;
import necesse.gfx.ui.ButtonColor;
import timeskip.TimeSkipManager;
import timeskip.TimeSkipMode;
import timeskip.packets.PacketRequestTimeSkip;

import java.awt.Rectangle;

/**
 * Compact native Necesse Form mounted inside SleepContainerForm when lying in bed.
 * Provides all 4 localized modes: Quick Skip (Work Hour / Nightfall), Manual Hour,
 * Skip Days (1-7), and Vanilla Free Sleep (x20).
 */
public class TimeSkipBedPanel extends Form {

    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 278;
    private static final int PAD = 12;

    private final Client client;
    private final FormLabel liveClockLabel;
    private final FormTextButton manualSkipBtn;
    private final FormTextButton daysSkipBtn;

    private int selectedHour = 12;
    private int selectedDays = 1;

    public TimeSkipBedPanel(Client client) {
        super("timeskip_bed_panel", PANEL_WIDTH, PANEL_HEIGHT);
        this.client = client;

        // Default manual hour to the next whole hour from current world time
        if (client != null && client.worldEntity != null) {
            this.selectedHour = (client.worldEntity.getDayTimeHour() + 1) % 24;
        }

        int y = PAD;

        // Title + Live Clock
        addComponent(new FormLabel(
                Localization.translate("timeskip", "title"),
                new FontOptions(18),
                FormLabel.ALIGN_LEFT,
                PAD,
                y
        ));

        this.liveClockLabel = addComponent(new FormLabel(
                formatCurrentTime(),
                new FontOptions(14),
                FormLabel.ALIGN_RIGHT,
                PANEL_WIDTH - PAD,
                y + 3
        ));
        y += 30;

        // --- Section 1: Quick Skip ---
        addComponent(new FormLabel(
                Localization.translate("timeskip", "quicksection"),
                new FontOptions(13),
                FormLabel.ALIGN_LEFT,
                PAD,
                y
        ));
        y += 18;

        int halfWidth = (PANEL_WIDTH - PAD * 2 - 8) / 2;
        FormTextButton workBtn = addComponent(new FormTextButton(
                Localization.translate("timeskip", "workhour"),
                PAD,
                y,
                halfWidth,
                FormInputSize.SIZE_24,
                ButtonColor.GREEN
        ));
        workBtn.onClicked(e -> sendRequest(TimeSkipMode.WORK_HOUR, 0));

        FormTextButton nightBtn = addComponent(new FormTextButton(
                Localization.translate("timeskip", "nighthour"),
                PAD + halfWidth + 8,
                y,
                halfWidth,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        nightBtn.onClicked(e -> sendRequest(TimeSkipMode.NIGHT_HOUR, 0));
        y += 34;

        // --- Section 2: Manual Hour ---
        addComponent(new FormLabel(
                Localization.translate("timeskip", "manualsection"),
                new FontOptions(13),
                FormLabel.ALIGN_LEFT,
                PAD,
                y
        ));
        y += 18;

        int stepBtnW = 34;
        int actionBtnW = PANEL_WIDTH - PAD * 2 - (stepBtnW * 2) - 12;

        FormTextButton hourMinus = addComponent(new FormTextButton(
                "-",
                PAD,
                y,
                stepBtnW,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        hourMinus.onClicked(e -> {
            selectedHour = (selectedHour + 23) % 24;
            updateDynamicLabels();
        });

        this.manualSkipBtn = addComponent(new FormTextButton(
                formatManualButton(),
                PAD + stepBtnW + 6,
                y,
                actionBtnW,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        this.manualSkipBtn.onClicked(e -> sendRequest(TimeSkipMode.MANUAL_HOUR, selectedHour));

        FormTextButton hourPlus = addComponent(new FormTextButton(
                "+",
                PANEL_WIDTH - PAD - stepBtnW,
                y,
                stepBtnW,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        hourPlus.onClicked(e -> {
            selectedHour = (selectedHour + 1) % 24;
            updateDynamicLabels();
        });
        y += 34;

        // --- Section 3: Skip Days (1 - 7) ---
        addComponent(new FormLabel(
                Localization.translate("timeskip", "dayssection"),
                new FontOptions(13),
                FormLabel.ALIGN_LEFT,
                PAD,
                y
        ));
        y += 18;

        FormTextButton daysMinus = addComponent(new FormTextButton(
                "-",
                PAD,
                y,
                stepBtnW,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        daysMinus.onClicked(e -> {
            if (selectedDays > TimeSkipManager.MIN_SKIP_DAYS) {
                selectedDays--;
                updateDynamicLabels();
            }
        });

        this.daysSkipBtn = addComponent(new FormTextButton(
                formatDaysButton(),
                PAD + stepBtnW + 6,
                y,
                actionBtnW,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        this.daysSkipBtn.onClicked(e -> sendRequest(TimeSkipMode.SKIP_DAYS, selectedDays));

        FormTextButton daysPlus = addComponent(new FormTextButton(
                "+",
                PANEL_WIDTH - PAD - stepBtnW,
                y,
                stepBtnW,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        daysPlus.onClicked(e -> {
            if (selectedDays < TimeSkipManager.MAX_SKIP_DAYS) {
                selectedDays++;
                updateDynamicLabels();
            }
        });
        y += 40;

        // --- Section 4: Vanilla Free Sleep (x20) ---
        FormTextButton freeBtn = addComponent(new FormTextButton(
                Localization.translate("timeskip", "freesleep"),
                PAD,
                y,
                PANEL_WIDTH - PAD * 2,
                FormInputSize.SIZE_24,
                ButtonColor.BASE
        ));
        freeBtn.onClicked(e -> sendRequest(TimeSkipMode.FREE_SLEEP, 0));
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

    private String formatCurrentTime() {
        if (client == null || client.worldEntity == null) {
            return "";
        }
        WorldEntity we = client.worldEntity;
        return Localization.translate(
                "timeskip",
                "currenttime",
                "day", String.valueOf(we.getDay()),
                "time", we.getDayTimeReadable()
        );
    }

    @Override
    public void draw(TickManager tickManager, PlayerMob perspective, Rectangle renderBox) {
        liveClockLabel.setText(formatCurrentTime());
        super.draw(tickManager, perspective, renderBox);
    }

    public void updatePosition(SleepContainerForm sleepForm, GameWindow window) {
        if (window == null) {
            return;
        }
        int hudW = window.getHudWidth();
        int hudH = window.getHudHeight();

        // Position neatly to the right of the native Wake Up / Set Spawn buttons
        int anchorRight = (hudW / 2) + 120;
        if (sleepForm != null && sleepForm.wakeUpButtonForm != null) {
            anchorRight = sleepForm.wakeUpButtonForm.getX() + sleepForm.wakeUpButtonForm.getWidth() + 16;
        }
        int posX = Math.min(anchorRight, hudW - getWidth() - 12);
        int posY = Math.max(12, Math.min((hudH / 2) - (getHeight() / 2) + 20, hudH - getHeight() - 12));
        setPosition(posX, posY);
    }
}
