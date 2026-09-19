package evil.hatred.client.ui.mainmenu;

import evil.hatred.api.utils.clickgui.render.builders.Builder;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadColorState;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadRadiusState;
import evil.hatred.api.utils.clickgui.render.builders.states.SizeState;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AccountsScreen extends Screen {
    private static final float CONTENT_WIDTH = 650.0f;
    private static final float CONTENT_HEIGHT = 320.0f;
    private static final float LEFT_WIDTH = 212.0f;
    private static final float PANEL_GAP = 12.0f;
    private static final float CARD_HEIGHT = 54.0f;
    private static final float CARD_GAP = 8.0f;
    private static final float DESKTOP_FIELD_Y = 16.0f;
    private static final float TEXT_SCALE = 1.1f;
    private static final long CLIENT_STARTED_AT = ManagementFactory.getRuntimeMXBean().getStartTime();
    private static final DateTimeFormatter SESSION_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private static final String PIN = "\uE210";
    private static final String PLUS = "\uE211";
    private static final String COPY = "\uE214";
    private static final String PERSON = "\uE216";

    private final Screen parent;
    private String nickname = "";
    private String search = "";
    private Focus focus = Focus.NONE;
    private int scrollRow;
    private String status = "";
    private final Animation screenAnimation = new Animation(260L, 0.0f, Easing.CUBIC_OUT);
    private final Animation nicknameFocusAnimation = new Animation(160L, 0.0f, Easing.CUBIC_OUT);
    private final Animation searchFocusAnimation = new Animation(160L, 0.0f, Easing.CUBIC_OUT);
    private final Map<UUID, Animation> cardAnimations = new HashMap<>();
    private final Map<UUID, Animation> cardHoverAnimations = new HashMap<>();
    private final Map<String, Animation> controlHoverAnimations = new HashMap<>();
    private final Set<UUID> deletingAccounts = new HashSet<>();
    private boolean clearAllPending;

    public AccountsScreen(Screen parent) {
        super(Text.literal("Accounts"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        drawBackground(context);
        DrawUtil.drawRoundBlur(0.0f, 0.0f, width, height, 0.0f, 0xFFFFFFFF, 12.0f);
        float entranceOffset = (1.0f - screenAnimation.run(1.0f)) * 8.0f;

        if (isCompact()) {
            renderCompact(context, mouseX, mouseY, entranceOffset);
            return;
        }

        float baseX = (width - CONTENT_WIDTH) * 0.5f;
        float baseY = (height - CONTENT_HEIGHT) * 0.5f + entranceOffset;
        float rightX = baseX + LEFT_WIDTH + PANEL_GAP;
        float rightWidth = CONTENT_WIDTH - LEFT_WIDTH - PANEL_GAP;

        panel(context, baseX, baseY, LEFT_WIDTH, 122.0f);
        plainPanel(context, baseX, baseY + 134.0f, LEFT_WIDTH, 90.0f);
        panel(context, rightX, baseY, rightWidth, CONTENT_HEIGHT);

        drawLeftPanel(context, baseX, baseY, mouseX, mouseY);
        drawCurrentSession(context, baseX, baseY + 134.0f);
        drawAccountList(context, rightX, baseY, rightWidth, mouseX, mouseY);
    }

    private void renderCompact(DrawContext context, int mouseX, int mouseY, float entranceOffset) {
        float x = 6.0f;
        float y = 6.0f + entranceOffset;
        float panelWidth = width - 12.0f;
        float panelHeight = height - 12.0f;
        float innerX = x + 8.0f;
        float innerWidth = panelWidth - 16.0f;

        panel(context, x, y, panelWidth, panelHeight);
        text(context, "ACCOUNTS", innerX, y + 8.0f, 7.2f, Color.WHITE);

        List<ClientAccountManager.AccountInfo> accounts = updateAccountAnimations(filteredAccounts());
        float inputY = y + 22.0f;
        float addWidth = 21.0f;
        float gap = 3.0f;
        float nicknameWidth = Math.max(58.0f, innerWidth * 0.42f);
        float addX = innerX + nicknameWidth + gap;
        float searchX = addX + addWidth + gap;
        float searchWidth = innerX + innerWidth - searchX;

        field(context, innerX, inputY, nicknameWidth, 21.0f, nickname, "Nickname",
                focus == Focus.NICKNAME,
                nicknameFocusAnimation.run(focus == Focus.NICKNAME ? 1.0f : 0.0f));
        boolean addHovered = inside(mouseX, mouseY, addX, inputY, addWidth, 21.0f);
        button(context, addX, inputY, addWidth, 21.0f, addHovered);
        icon(context, PLUS, addX + 5.6f, inputY + 3.5f, 14.0f,
                addHovered ? new Color(91, 218, 235) : Color.WHITE);
        field(context, searchX, inputY, searchWidth, 21.0f, search, "Search",
                focus == Focus.SEARCH,
                searchFocusAnimation.run(focus == Focus.SEARCH ? 1.0f : 0.0f));

        float cardsY = y + 49.0f;
        float footerY = y + panelHeight - 8.0f;
        float cardHeight = 28.0f;
        float cardGap = 3.0f;
        int visibleRows = Math.max(1, (int) ((footerY - cardsY) / (cardHeight + cardGap)));
        scrollRow = Math.max(0, Math.min(scrollRow, Math.max(0, accounts.size() - visibleRows)));

        context.enableScissor(Math.round(innerX), Math.round(cardsY),
                Math.round(innerX + innerWidth), Math.round(footerY));
        for (int index = scrollRow; index < Math.min(accounts.size(), scrollRow + visibleRows); index++) {
            float cardY = cardsY + (index - scrollRow) * (cardHeight + cardGap);
            ClientAccountManager.AccountInfo account = accounts.get(index);
            boolean hovered = inside(mouseX, mouseY, innerX, cardY, innerWidth, cardHeight);
            float visibility = cardVisibility(account);
            float hover = cardHover(account, hovered);
            drawCompactCard(context, account, innerX, cardY + (1.0f - visibility) * 5.0f,
                    innerWidth, visibility, hover);
        }
        context.disableScissor();

        if (accounts.isEmpty()) {
            String empty = "No accounts found";
            text(context, empty, innerX + (innerWidth - textWidth(empty, 7.0f)) * 0.5f,
                    cardsY + 13.0f, 7.0f, new Color(155, 181, 190));
        }

        float clearX = innerX + innerWidth - 49.0f;
        float microsoftX = clearX - 62.0f;
        boolean microsoftHovered = inside(mouseX, mouseY, microsoftX, footerY - 10.0f, 59.0f, 12.0f);
        button(context, microsoftX, footerY - 10.0f, 59.0f, 12.0f, microsoftHovered);
        drawMicrosoftIcon(context, microsoftX + 5.0f, footerY - 7.5f, 7.0f,
                microsoftHovered ? Color.WHITE : new Color(218, 225, 229));
        float compactLabelWidth = textWidth("Microsoft", 5.0f);
        text(context, "Microsoft", microsoftX + (59.0f - compactLabelWidth) * 0.5f,
                footerY - 7.0f, 5.0f,
                microsoftHovered ? new Color(255, 255, 255) : new Color(218, 225, 229));
        boolean clearHovered = inside(mouseX, mouseY, clearX, footerY - 10.0f, 49.0f, 12.0f);
        button(context, clearX, footerY - 10.0f, 49.0f, 12.0f, clearHovered);
        text(context, "Clear all", clearX + 10.0f, footerY - 7.0f, 5.2f,
                clearHovered ? new Color(255, 255, 255) : new Color(218, 225, 229));
    }

    private void drawCompactCard(
            DrawContext context,
            ClientAccountManager.AccountInfo account,
            float x,
            float y,
            float cardWidth,
            float visibility,
            float hover
    ) {
        String currentName = client == null || client.getSession() == null ? "" : client.getSession().getUsername();
        boolean active = account.name().equalsIgnoreCase(currentName);
        if (active) {
            DrawUtil.drawRound(x, y, cardWidth, 28.0f, 5.0f,
                    fade(rgba(172, 176, 185, 155), visibility));
            DrawUtil.drawRound(x + 0.8f, y + 0.8f, cardWidth - 1.6f, 26.4f, 4.3f,
                    fade(mixRgba(rgba(12, 19, 26, 178), rgba(52, 55, 63, 210), hover), visibility));
        } else {
            DrawUtil.drawRound(x, y, cardWidth, 28.0f, 5.0f,
                    fade(mixRgba(rgba(12, 19, 26, 178), rgba(52, 55, 63, 210), hover), visibility));
        }
        drawHead(context, account.uuid(), x + 5.0f, y + 4.0f, 20.0f, visibility);
        float nameX = x + 31.0f;
        if (account.online()) {
            drawMicrosoftIcon(context, nameX, alignedIconY(y + 6.0f, 6.8f, 7.0f), 7.0f,
                    fade(new Color(220, 223, 229), visibility));
            nameX += 10.0f;
        }
        float compactNameWidth = cardWidth - (account.online() ? 86.0f : 76.0f);
        String name = trim(account.name(), compactNameWidth, 6.8f);
        text(context, name, nameX, y + 6.0f, 6.8f, fade(new Color(218, 221, 227), visibility));
        icon(context, COPY, nameX + textWidth(name, 6.8f) + 3.0f,
                alignedIconY(y + 6.0f, 6.8f, 7.0f), 7.0f,
                fade(new Color(170, 176, 184), visibility));
        text(context, accountDate(account.createdAt()), x + 31.0f, y + 17.0f, 5.1f,
                fade(new Color(157, 161, 171), visibility));
        icon(context, PIN, x + cardWidth - 19.0f, y + 9.0f, 10.0f,
                fade(account.pinned() ? new Color(255, 221, 25) : new Color(155, 173, 180), visibility));
    }

    private void drawLeftPanel(DrawContext context, float x, float y, double mouseX, double mouseY) {
        float inputX = x + 22.0f;
        float inputY = y + DESKTOP_FIELD_Y;
        float inputWidth = 128.0f;
        float addX = x + 158.0f;

        field(context, inputX, inputY, inputWidth, 29.0f, nickname, "Enter nickname",
                focus == Focus.NICKNAME,
                nicknameFocusAnimation.run(focus == Focus.NICKNAME ? 1.0f : 0.0f));
        boolean addHovered = inside(mouseX, mouseY, addX, inputY, 30.0f, 29.0f);
        button(context, addX, inputY, 30.0f, 29.0f, addHovered);
        icon(context, PLUS, addX + 9.1f, inputY + 6.5f, 16.0f,
                addHovered ? new Color(91, 218, 235) : Color.WHITE);

        float microsoftY = y + 53.0f;
        boolean microsoftHovered = inside(mouseX, mouseY, inputX, microsoftY, 166.0f, 24.0f);
        button(context, inputX, microsoftY, 166.0f, 24.0f, microsoftHovered);
        String microsoftLabel = "Microsoft";
        float microsoftLabelWidth = textWidth(microsoftLabel, 7.0f);
        drawMicrosoftIcon(context, inputX + 12.0f, microsoftY + 7.5f, 9.0f,
                microsoftHovered ? Color.WHITE : new Color(218, 225, 229));
        text(context, microsoftLabel, inputX + (166.0f - microsoftLabelWidth) * 0.5f,
                microsoftY + 8.0f, 7.0f,
                microsoftHovered ? new Color(255, 255, 255) : new Color(218, 225, 229));

        float clearY = y + 81.0f;
        boolean clearHovered = inside(mouseX, mouseY, inputX, clearY, 166.0f, 24.0f);
        button(context, inputX, clearY, 166.0f, 24.0f, clearHovered);
        String clearLabel = "Clear all";
        text(context, clearLabel, inputX + (166.0f - textWidth(clearLabel, 7.0f)) * 0.5f,
                clearY + 8.0f, 7.0f,
                clearHovered ? new Color(255, 255, 255) : new Color(218, 225, 229));

    }

    private void drawCurrentSession(DrawContext context, float x, float y) {
        String currentName = client == null || client.getSession() == null
                ? "Unknown"
                : client.getSession().getUsername();
        UUID currentUuid = client == null || client.getSession() == null
                ? ClientAccountManager.offlineUuid(currentName)
                : client.getSession().getUuidOrNull();
        if (currentUuid == null) {
            currentUuid = ClientAccountManager.offlineUuid(currentName);
        }

        text(context, "Current session", x + 18.0f, y + 17.0f, 6.8f, new Color(240, 241, 244));

        String uptime = sessionUptime();
        text(context, uptime, x + LEFT_WIDTH - 20.0f - textWidth(uptime, 6.2f), y + 17.0f,
                6.2f, new Color(170, 174, 183));

        drawHead(context, currentUuid, x + 18.0f, y + 35.0f, 39.0f);
        float accountRowY = y + 42.0f;
        float renderedNameSize = 9.0f * TEXT_SCALE;
        float personSize = 9.5f;
        personIcon(
                context,
                x + 68.0f,
                accountRowY + (renderedNameSize - personSize) * 0.5f,
                personSize,
                new Color(222, 224, 230)
        );

        String shownName = trim(currentName, 91.0f, 9.0f);
        float contentGap = 5.0f;
        float nameX = x + 68.0f + personSize + contentGap;
        text(context, shownName, nameX, accountRowY, 9.0f, new Color(240, 241, 244));
        icon(context, COPY, nameX + textWidth(shownName, 9.0f) + 4.0f,
                alignedIconY(accountRowY, 9.0f, 8.0f), 8.0f, new Color(190, 193, 201));

        String startedAt = SESSION_DATE_FORMAT.format(
                Instant.ofEpochMilli(CLIENT_STARTED_AT).atZone(ZoneId.systemDefault())
        );
        text(context, startedAt, x + 68.0f, accountRowY + renderedNameSize + contentGap,
                6.5f, new Color(151, 155, 165));
    }

    private void drawAccountList(
            DrawContext context,
            float x,
            float y,
            float panelWidth,
            double mouseX,
            double mouseY
    ) {
        float searchX = x + 22.0f;
        float searchY = y + DESKTOP_FIELD_Y;
        float searchWidth = panelWidth - 44.0f;
        field(context, searchX, searchY, searchWidth, 29.0f, search, "Search nickname",
                focus == Focus.SEARCH,
                searchFocusAnimation.run(focus == Focus.SEARCH ? 1.0f : 0.0f));
        drawSearchIcon(context, searchX + searchWidth - 17.0f, searchY + 10.0f);

        List<ClientAccountManager.AccountInfo> accounts = updateAccountAnimations(filteredAccounts());
        int totalRows = (accounts.size() + 1) / 2;
        scrollRow = Math.max(0, Math.min(scrollRow, Math.max(0, totalRows - 4)));

        float cardsX = x + 22.0f;
        float cardsY = y + 53.0f;
        float cardWidth = (searchWidth - 10.0f) * 0.5f;
        float listBottom = y + CONTENT_HEIGHT - 12.0f;
        context.enableScissor(
                Math.round(cardsX),
                Math.round(cardsY),
                Math.round(cardsX + searchWidth),
                Math.round(listBottom)
        );

        for (int index = scrollRow * 2; index < accounts.size(); index++) {
            int visibleIndex = index - scrollRow * 2;
            int row = visibleIndex / 2;
            int column = visibleIndex % 2;
            float cardX = cardsX + column * (cardWidth + 10.0f);
            float cardY = cardsY + row * (CARD_HEIGHT + CARD_GAP);
            if (cardY >= listBottom) {
                break;
            }
            ClientAccountManager.AccountInfo account = accounts.get(index);
            boolean hovered = inside(mouseX, mouseY, cardX, cardY, cardWidth, CARD_HEIGHT);
            float visibility = cardVisibility(account);
            float hover = cardHover(account, hovered);
            drawAccountCard(context, account, cardX, cardY + (1.0f - visibility) * 7.0f,
                    cardWidth, visibility, hover);
        }
        context.disableScissor();

        if (accounts.isEmpty()) {
            String empty = "No accounts found";
            float emptyWidth = textWidth(empty, 8.0f);
            text(context, empty, x + panelWidth * 0.5f - emptyWidth * 0.5f, y + 157.0f, 8.0f,
                    new Color(155, 158, 168));
        }
    }

    private void drawAccountCard(
            DrawContext context,
            ClientAccountManager.AccountInfo account,
            float x,
            float y,
            float width,
            float visibility,
            float hover
    ) {
        String currentName = client == null || client.getSession() == null
                ? ""
                : client.getSession().getUsername();
        boolean active = account.name().equalsIgnoreCase(currentName);
        if (active) {
            DrawUtil.drawRound(x, y, width, CARD_HEIGHT, 6.0f,
                    fade(rgba(172, 176, 185, 160), visibility));
            DrawUtil.drawRound(x + 0.9f, y + 0.9f, width - 1.8f, CARD_HEIGHT - 1.8f, 5.2f,
                    fade(mixRgba(rgba(13, 18, 25, 184), rgba(55, 58, 66, 218), hover), visibility));
        } else {
            DrawUtil.drawRound(x, y, width, CARD_HEIGHT, 6.0f,
                    fade(mixRgba(rgba(13, 18, 25, 184), rgba(55, 58, 66, 218), hover), visibility));
        }
        drawHead(context, account.uuid(), x + 10.0f, y + 8.0f, 38.0f, visibility);

        float nameX = x + 58.0f;
        if (account.online()) {
            drawMicrosoftIcon(context, nameX, alignedIconY(y + 14.0f, 7.6f, 9.0f), 9.0f,
                    fade(new Color(222, 224, 230), visibility));
            nameX += 13.0f;
        }
        float nameWidth = width - (account.online() ? 125.0f : 112.0f);
        String name = trim(account.name(), nameWidth, 7.6f);
        text(context, name, nameX, y + 14.0f, 7.6f, fade(new Color(218, 220, 226), visibility));
        icon(context, COPY, nameX + textWidth(name, 7.6f) + 4.0f,
                alignedIconY(y + 14.0f, 7.6f, 8.0f), 8.0f,
                fade(new Color(155, 158, 168), visibility));
        text(context, accountDate(account.createdAt()), x + 58.0f, y + 29.0f, 6.3f,
                fade(new Color(145, 149, 159), visibility));

        Color pinColor = account.pinned()
                ? new Color(255, 221, 25)
                : new Color(139, 142, 152);
        icon(context, PIN, x + width - 23.0f, y + (CARD_HEIGHT - 11.0f) * 0.5f, 11.0f,
                fade(pinColor, visibility));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 && button != 1) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if (isCompact()) {
            return compactMouseClicked(mouseX, mouseY, button);
        }

        float baseX = (width - CONTENT_WIDTH) * 0.5f;
        float baseY = (height - CONTENT_HEIGHT) * 0.5f
                + (1.0f - screenAnimation.getValue()) * 8.0f;
        float rightX = baseX + LEFT_WIDTH + PANEL_GAP;
        float rightWidth = CONTENT_WIDTH - LEFT_WIDTH - PANEL_GAP;
        float inputX = baseX + 22.0f;
        float inputY = baseY + DESKTOP_FIELD_Y;

        float searchX = rightX + 22.0f;
        float searchY = baseY + DESKTOP_FIELD_Y;
        float searchWidth = rightWidth - 44.0f;
        if (button == 0) {
            focus = Focus.NONE;
            if (inside(mouseX, mouseY, inputX, inputY, 128.0f, 29.0f)) {
                focus = Focus.NICKNAME;
                return true;
            }
            if (inside(mouseX, mouseY, baseX + 158.0f, inputY, 30.0f, 29.0f)) {
                addNickname();
                return true;
            }
            if (inside(mouseX, mouseY, inputX, baseY + 53.0f, 166.0f, 24.0f)) {
                openMicrosoftLogin();
                return true;
            }
            if (inside(mouseX, mouseY, inputX, baseY + 81.0f, 166.0f, 24.0f)) {
                clearAccounts();
                return true;
            }
            String currentName = client.getSession() == null ? "" : client.getSession().getUsername();
            String shownCurrentName = trim(currentName, 91.0f, 9.0f);
            float currentNameX = baseX + 68.0f + 9.5f + 5.0f;
            float currentCopyX = currentNameX + textWidth(shownCurrentName, 9.0f) + 4.0f;
            float currentCopyY = baseY + 134.0f + 42.0f;
            if (inside(mouseX, mouseY, currentCopyX - 2.0f, currentCopyY - 2.0f, 12.0f, 12.0f)) {
                client.keyboard.setClipboard(currentName);
                status = "Current nickname copied";
                return true;
            }
            if (inside(mouseX, mouseY, searchX, searchY, searchWidth, 29.0f)) {
                focus = Focus.SEARCH;
                return true;
            }
        }

        List<ClientAccountManager.AccountInfo> accounts = filteredAccounts();
        float cardsY = baseY + 53.0f;
        float cardWidth = (searchWidth - 10.0f) * 0.5f;
        for (int index = scrollRow * 2; index < accounts.size(); index++) {
            int visibleIndex = index - scrollRow * 2;
            int row = visibleIndex / 2;
            int column = visibleIndex % 2;
            if (row >= 4) {
                break;
            }
            float cardX = searchX + column * (cardWidth + 10.0f);
            float cardY = cardsY + row * (CARD_HEIGHT + CARD_GAP);
            ClientAccountManager.AccountInfo account = accounts.get(index);
            cardY += (1.0f - cardVisibility(account)) * 7.0f;
            if (!inside(mouseX, mouseY, cardX, cardY, cardWidth, CARD_HEIGHT)) {
                continue;
            }

            try {
                if (button == 1) {
                    startDeleting(account);
                } else if (inside(mouseX, mouseY, cardX + cardWidth - 31.0f, cardY, 31.0f, CARD_HEIGHT)) {
                    ClientAccountManager.pin(account);
                    status = account.pinned() ? "Account unpinned" : "Account pinned";
                } else {
                    float nameX = cardX + 58.0f + (account.online() ? 13.0f : 0.0f);
                    float nameWidth = cardWidth - (account.online() ? 125.0f : 112.0f);
                    String shownName = trim(account.name(), nameWidth, 7.6f);
                    float copyX = nameX + textWidth(shownName, 7.6f) + 4.0f;
                    if (inside(mouseX, mouseY, copyX - 2.0f, cardY + 8.0f, 12.0f, 16.0f)) {
                        client.keyboard.setClipboard(account.name());
                        status = "Nickname copied";
                    } else {
                        ClientAccountManager.login(client, account, value -> status = value);
                    }
                }
            } catch (IOException exception) {
                status = "Unable to update accounts";
            }
            return true;
        }
        return true;
    }

    private boolean compactMouseClicked(double mouseX, double mouseY, int button) {
        float x = 6.0f;
        float y = 6.0f + (1.0f - screenAnimation.getValue()) * 8.0f;
        float panelWidth = width - 12.0f;
        float panelHeight = height - 12.0f;
        float innerX = x + 8.0f;
        float innerWidth = panelWidth - 16.0f;
        float inputY = y + 22.0f;
        float addWidth = 21.0f;
        float gap = 3.0f;
        float nicknameWidth = Math.max(58.0f, innerWidth * 0.42f);
        float addX = innerX + nicknameWidth + gap;
        float searchX = addX + addWidth + gap;
        float searchWidth = innerX + innerWidth - searchX;

        if (button == 0) {
            focus = Focus.NONE;
            if (inside(mouseX, mouseY, innerX, inputY, nicknameWidth, 21.0f)) {
                focus = Focus.NICKNAME;
                return true;
            }
            if (inside(mouseX, mouseY, addX, inputY, addWidth, 21.0f)) {
                addNickname();
                return true;
            }
            if (inside(mouseX, mouseY, searchX, inputY, searchWidth, 21.0f)) {
                focus = Focus.SEARCH;
                return true;
            }
        }

        float cardsY = y + 49.0f;
        float footerY = y + panelHeight - 8.0f;
        float cardHeight = 28.0f;
        float cardGap = 3.0f;
        int visibleRows = Math.max(1, (int) ((footerY - cardsY) / (cardHeight + cardGap)));
        List<ClientAccountManager.AccountInfo> accounts = filteredAccounts();
        for (int index = scrollRow; index < Math.min(accounts.size(), scrollRow + visibleRows); index++) {
            float cardY = cardsY + (index - scrollRow) * (cardHeight + cardGap);
            ClientAccountManager.AccountInfo account = accounts.get(index);
            cardY += (1.0f - cardVisibility(account)) * 5.0f;
            if (!inside(mouseX, mouseY, innerX, cardY, innerWidth, cardHeight)) {
                continue;
            }
            try {
                if (button == 1) {
                    startDeleting(account);
                } else if (inside(mouseX, mouseY, innerX + innerWidth - 25.0f, cardY, 25.0f, cardHeight)) {
                    ClientAccountManager.pin(account);
                    status = account.pinned() ? "Account unpinned" : "Account pinned";
                } else {
                    float nameX = innerX + 31.0f + (account.online() ? 10.0f : 0.0f);
                    float nameWidth = innerWidth - (account.online() ? 86.0f : 76.0f);
                    String shownName = trim(account.name(), nameWidth, 6.8f);
                    float copyX = nameX + textWidth(shownName, 6.8f) + 3.0f;
                    if (inside(mouseX, mouseY, copyX - 2.0f, cardY + 3.0f, 11.0f, 13.0f)) {
                        client.keyboard.setClipboard(account.name());
                        status = "Nickname copied";
                    } else {
                        ClientAccountManager.login(client, account, value -> status = value);
                    }
                }
            } catch (IOException exception) {
                status = "Unable to update accounts";
            }
            return true;
        }

        float clearX = innerX + innerWidth - 49.0f;
        float microsoftX = clearX - 62.0f;
        if (button == 0 && inside(mouseX, mouseY, microsoftX, footerY - 10.0f, 59.0f, 12.0f)) {
            openMicrosoftLogin();
            return true;
        }
        if (button == 0 && inside(mouseX, mouseY, clearX, footerY - 10.0f, 49.0f, 12.0f)) {
            clearAccounts();
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isCompact() && verticalAmount != 0.0) {
            float entranceOffset = (1.0f - screenAnimation.getValue()) * 8.0f;
            float cardsY = 55.0f + entranceOffset;
            float footerY = height - 14.0f + entranceOffset;
            int visibleRows = Math.max(1, (int) ((footerY - cardsY) / 31.0f));
            int maxScroll = Math.max(0, filteredAccounts().size() - visibleRows);
            scrollRow = Math.max(0,
                    Math.min(scrollRow - (int) Math.signum(verticalAmount), maxScroll));
            return true;
        }

        float baseX = (width - CONTENT_WIDTH) * 0.5f;
        float baseY = (height - CONTENT_HEIGHT) * 0.5f
                + (1.0f - screenAnimation.getValue()) * 8.0f;
        float rightX = baseX + LEFT_WIDTH + PANEL_GAP;
        float rightWidth = CONTENT_WIDTH - LEFT_WIDTH - PANEL_GAP;
        if (inside(mouseX, mouseY, rightX, baseY, rightWidth, CONTENT_HEIGHT) && verticalAmount != 0.0) {
            int rows = (filteredAccounts().size() + 1) / 2;
            scrollRow = Math.max(0, Math.min(scrollRow - (int) Math.signum(verticalAmount), Math.max(0, rows - 4)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (focus != Focus.NONE) {
                focus = Focus.NONE;
            } else {
                close();
            }
            return true;
        }
        if (focus == Focus.NONE) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        String value = focusedText();
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !value.isEmpty()) {
            setFocusedText(value.substring(0, value.length() - 1));
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_V && hasControlDown()) {
            String clipboard = client.keyboard.getClipboard();
            appendFocused(clipboard);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER && focus == Focus.NICKNAME) {
            addNickname();
            return true;
        }
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (focus == Focus.NONE || Character.isISOControl(chr)) {
            return super.charTyped(chr, modifiers);
        }
        appendFocused(String.valueOf(chr));
        return true;
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void addNickname() {
        String clean = nickname.strip();
        if (clean.length() < 3 || clean.length() > 16 || !clean.matches("[A-Za-z0-9_]+")) {
            status = "Nickname must contain 3-16 valid characters";
            return;
        }
        try {
            ClientAccountManager.addOffline(clean);
            nickname = "";
            status = "Account added";
        } catch (IOException exception) {
            status = "Unable to save account";
        }
    }

    private List<ClientAccountManager.AccountInfo> updateAccountAnimations(
            List<ClientAccountManager.AccountInfo> accounts
    ) {
        boolean changed = false;
        boolean allHidden = !accounts.isEmpty();
        for (ClientAccountManager.AccountInfo account : accounts) {
            Animation animation = cardAnimations.computeIfAbsent(
                    account.uuid(),
                    ignored -> new Animation(220L, 0.0f, Easing.CUBIC_OUT)
            );
            float visibility = animation.run(
                    deletingAccounts.contains(account.uuid()) ? 0.0f : 1.0f
            );
            if (visibility > 0.01f) {
                allHidden = false;
            }
            if (!clearAllPending
                    && deletingAccounts.contains(account.uuid())
                    && visibility <= 0.01f) {
                try {
                    ClientAccountManager.delete(account);
                    status = "";
                    changed = true;
                } catch (IOException exception) {
                    status = "Unable to update accounts";
                }
                deletingAccounts.remove(account.uuid());
                cardAnimations.remove(account.uuid());
                cardHoverAnimations.remove(account.uuid());
            }
        }

        if (clearAllPending && (accounts.isEmpty() || allHidden)) {
            try {
                ClientAccountManager.clear();
                scrollRow = 0;
                status = "";
                changed = true;
            } catch (IOException exception) {
                status = "Unable to clear accounts";
            }
            clearAllPending = false;
            deletingAccounts.clear();
            cardAnimations.clear();
            cardHoverAnimations.clear();
        }
        return changed ? filteredAccounts() : accounts;
    }

    private float cardVisibility(ClientAccountManager.AccountInfo account) {
        Animation animation = cardAnimations.get(account.uuid());
        return animation == null ? 1.0f : clamp01(animation.getValue());
    }

    private float cardHover(ClientAccountManager.AccountInfo account, boolean hovered) {
        return cardHoverAnimations.computeIfAbsent(
                account.uuid(),
                ignored -> new Animation(150L, 0.0f, Easing.CUBIC_OUT)
        ).run(hovered ? 1.0f : 0.0f);
    }

    private void startDeleting(ClientAccountManager.AccountInfo account) {
        deletingAccounts.add(account.uuid());
        focus = Focus.NONE;
    }

    private void clearAccounts() {
        List<ClientAccountManager.AccountInfo> accounts = filteredAccounts();
        if (accounts.isEmpty()) {
            return;
        }
        clearAllPending = true;
        accounts.forEach(account -> deletingAccounts.add(account.uuid()));
    }

    private void openMicrosoftLogin() {
        IasAccountBridge.openMicrosoftLogin(
                client,
                this,
                account -> scrollRow = 0,
                value -> status = value
        );
    }

    private List<ClientAccountManager.AccountInfo> filteredAccounts() {
        String query = search.strip().toLowerCase(Locale.ROOT);
        return ClientAccountManager.accounts().stream()
                .filter(account -> query.isEmpty() || account.name().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    private boolean isCompact() {
        return width < CONTENT_WIDTH + 20.0f || height < CONTENT_HEIGHT + 20.0f;
    }

    private String focusedText() {
        return focus == Focus.NICKNAME ? nickname : search;
    }

    private void setFocusedText(String value) {
        if (focus == Focus.NICKNAME) {
            nickname = value;
        } else {
            search = value;
            scrollRow = 0;
        }
    }

    private void appendFocused(String addition) {
        String clean = addition.replace("\r", "").replace("\n", "");
        int max = focus == Focus.NICKNAME ? 16 : 48;
        String combined = focusedText() + clean;
        setFocusedText(combined.substring(0, Math.min(max, combined.length())));
    }

    private static String sessionUptime() {
        long totalSeconds = Math.max(0L, (System.currentTimeMillis() - CLIENT_STARTED_AT) / 1000L);
        long hours = totalSeconds / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        return String.format(Locale.ROOT, "%dh %dm %ds", hours, minutes, seconds);
    }

    private static String accountDate(long createdAt) {
        return SESSION_DATE_FORMAT.format(
                Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault())
        );
    }

    private void drawBackground(DrawContext context) {
        MainMenuTheme theme = MainMenuTheme.getSelected();
        int backgroundWidth = theme.getTextureWidth();
        int backgroundHeight = theme.getTextureHeight();
        float screenAspect = (float) width / height;
        float imageAspect = (float) backgroundWidth / backgroundHeight;
        float sourceX = 0.0f;
        float sourceY = 0.0f;
        float sourceWidth = backgroundWidth;
        float sourceHeight = backgroundHeight;
        if (imageAspect > screenAspect) {
            sourceWidth = backgroundHeight * screenAspect;
            sourceX = (backgroundWidth - sourceWidth) * 0.5f;
        } else if (imageAspect < screenAspect) {
            sourceHeight = backgroundWidth / screenAspect;
            sourceY = (backgroundHeight - sourceHeight) * 0.5f;
        }
        context.drawTexture(
                RenderLayer::getGuiTextured,
                theme.getBackground(),
                0,
                0,
                sourceX,
                sourceY,
                width,
                height,
                Math.round(sourceWidth),
                Math.round(sourceHeight),
                backgroundWidth,
                backgroundHeight
        );
        context.fill(0, 0, width, height, 0x3D071017);
    }

    private static void panel(DrawContext context, float x, float y, float width, float height) {
        plainPanel(context, x, y, width, height);
        DrawUtil.drawRound(x + 1.6f, y + 1.6f, width - 3.2f, 25.0f, 10.4f,
                rgba(126, 207, 224, 20));
    }

    private static void plainPanel(DrawContext context, float x, float y, float width, float height) {
        DrawUtil.drawRound(x, y, width, height, 12.0f, rgba(215, 240, 246, 82));
        DrawUtil.drawRound(x + 0.8f, y + 0.8f, width - 1.6f, height - 1.6f, 11.3f,
                rgba(7, 14, 21, 186));
    }

    private static void field(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            String value,
            String placeholder,
            boolean focused,
            float focusProgress
    ) {
        int red = Math.round(9.0f + 19.0f * focusProgress);
        int green = Math.round(17.0f + 17.0f * focusProgress);
        int blue = Math.round(24.0f + 18.0f * focusProgress);
        int alpha = Math.round(180.0f + 30.0f * focusProgress);
        DrawUtil.drawRound(
                x,
                y,
                width,
                height,
                5.0f,
                rgba(red, green, blue, alpha)
        );
        String shown = value.isEmpty() && !focused ? placeholder : trim(value, width - 16.0f, 7.5f);
        Color baseColor = value.isEmpty() ? new Color(145, 148, 158) : new Color(232, 233, 238);
        text(context, shown, x + 9.0f, y + 10.0f, 7.5f, baseColor);
    }

    private void button(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            boolean hovered
    ) {
        String key = Math.round(x) + ":" + Math.round(y) + ":" + Math.round(width) + ":" + Math.round(height);
        float hover = controlHoverAnimations.computeIfAbsent(
                key,
                ignored -> new Animation(150L, 0.0f, Easing.CUBIC_OUT)
        ).run(hovered ? 1.0f : 0.0f);
        DrawUtil.drawRound(x, y, width, height, 5.0f,
                mixRgba(rgba(20, 31, 40, 190), rgba(63, 116, 129, 224), hover));
        DrawUtil.drawRound(x + 0.7f, y + 0.7f, width - 1.4f, height - 1.4f, 4.4f,
                mixRgba(rgba(15, 22, 30, 118), rgba(59, 91, 105, 150), hover));
    }

    private static void drawMicrosoftIcon(
            DrawContext context,
            float x,
            float y,
            float size,
            Color color
    ) {
        Builder.text()
                .font(Fonts.ICONS2.get())
                .text(":")
                .size(size)
                .thickness(0.05f)
                .smoothness(0.45f)
                .color(color)
                .build()
                .render(context.getMatrices().peek().getPositionMatrix(), x, y);
    }

    private static void personIcon(DrawContext context, float x, float y, float size, Color color) {
        Builder.text()
                .font(Fonts.PERSON_ICON.get())
                .text(PERSON)
                .size(size)
                .thickness(0.05f)
                .smoothness(0.45f)
                .color(color)
                .build()
                .render(context.getMatrices().peek().getPositionMatrix(), x, y);
    }

    private static void drawHead(DrawContext context, UUID uuid, float x, float y, float size) {
        drawHead(context, uuid, x, y, size, 1.0f);
    }

    private static void drawHead(
            DrawContext context,
            UUID uuid,
            float x,
            float y,
            float size,
            float alpha
    ) {
        Identifier texture = DefaultSkinHelper.getSkinTextures(uuid).texture();
        int textureId = MinecraftClient.getInstance().getTextureManager().getTexture(texture).getGlId();
        Color tint = new Color(255, 255, 255, Math.round(255.0f * clamp01(alpha)));
        Builder.texture()
                .size(new SizeState(size, size))
                .radius(new QuadRadiusState(4.0f))
                .color(new QuadColorState(tint))
                .texture(8.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f, textureId)
                .nearest(true)
                .smoothness(1.0f)
                .build()
                .render(context.getMatrices().peek().getPositionMatrix(), x, y);
        Builder.texture()
                .size(new SizeState(size, size))
                .radius(new QuadRadiusState(4.0f))
                .color(new QuadColorState(tint))
                .texture(40.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f, textureId)
                .nearest(true)
                .smoothness(1.0f)
                .build()
                .render(context.getMatrices().peek().getPositionMatrix(), x, y);
    }

    private static void icon(DrawContext context, String icon, float x, float y, float size, Color color) {
        Builder.text()
                .font(Fonts.ACCOUNT_ICONS.get())
                .text(icon)
                .size(size)
                .thickness(0.05f)
                .smoothness(0.45f)
                .color(color)
                .build()
                .render(context.getMatrices().peek().getPositionMatrix(), x, y);
    }

    private static void drawSearchIcon(DrawContext context, float x, float y) {
        Builder.text()
                .font(Fonts.LUPA.get())
                .text("a")
                .size(9.0f)
                .thickness(0.05f)
                .smoothness(0.45f)
                .color(new Color(224, 226, 232))
                .build()
                .render(context.getMatrices().peek().getPositionMatrix(), x, y);
    }

    private static void text(
            DrawContext context,
            String value,
            float x,
            float y,
            float size,
            Color color
    ) {
        evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.drawText(
                context.getMatrices(),
                value,
                x,
                y,
                size * TEXT_SCALE,
                color
        );
    }

    private static float textWidth(String value, float size) {
        return evil.hatred.api.utils.render.fonts.Fonts.SF_MEDIUM.getWidth(value, size * TEXT_SCALE);
    }

    private static String trim(String value, float maxWidth, float size) {
        if (textWidth(value, size) <= maxWidth) {
            return value;
        }
        String suffix = "...";
        String result = value;
        while (!result.isEmpty() && textWidth(result + suffix, size) > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result + suffix;
    }

    private static float alignedIconY(float textY, float textSize, float iconSize) {
        return textY + (textSize * TEXT_SCALE - iconSize) * 0.5f;
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, alpha)));
    }

    private static Color fade(Color color, float alpha) {
        return withAlpha(color, Math.round(color.getAlpha() * clamp01(alpha)));
    }

    private static int fade(int color, float alpha) {
        int fadedAlpha = Math.round((color >>> 24) * clamp01(alpha));
        return (color & 0x00FFFFFF) | fadedAlpha << 24;
    }

    private static int mixRgba(int from, int to, float progress) {
        float value = clamp01(progress);
        int alpha = Math.round((from >>> 24) + ((to >>> 24) - (from >>> 24)) * value);
        int red = Math.round((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * value);
        int green = Math.round((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * value);
        int blue = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * value);
        return rgba(red, green, blue, alpha);
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    private static int rgba(int red, int green, int blue, int alpha) {
        return new Color(red, green, blue, alpha).getRGB();
    }

    private static boolean inside(
            double mouseX,
            double mouseY,
            float x,
            float y,
            float width,
            float height
    ) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private enum Focus {
        NONE,
        NICKNAME,
        SEARCH
    }
}
