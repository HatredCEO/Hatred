package evil.hatred.api.utils.other;

import lombok.experimental.UtilityClass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import evil.hatred.api.system.backend.Pair;
import evil.hatred.api.system.configs.FriendManager;
import evil.hatred.client.modules.impl.other.NameProtect;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class ReplaceUtil {
    private static final long OTHER_NAMES_CACHE_MS = 500L;
    private static final Pattern CHAT_GRACZ_PATTERN = Pattern.compile("(?iu)(\\bGracz\\s+)([A-Za-z0-9_]{3,16})");
    private static final Pattern CHAT_KILL_VICTIM_PATTERN = Pattern.compile("(?iu)(\\bzabi(?:\\u0142|l)\\s+)([A-Za-z0-9_]{3,16})");
    private static final Pattern LEGACY_FORMATTING_PREFIX = Pattern.compile("^((?:\\u00A7[0-9A-FK-ORa-fk-or])+)");
    private static long otherNamesCacheTime;
    private static String otherNamesCacheSessionName;
    private static List<String> otherNamesCache = List.of();

    public Text replace(Text input, String target, String replacement) {
        if (input == null || target == null || replacement == null) return input;
        MutableText result = Text.empty().setStyle(input.getStyle());
        appendReplaced(result, input, target, replacement);
        return result;
    }

    private void appendReplaced(MutableText result, Text current, String target, String replacement) {
        TextContent content = current.getContent();
        Style style = current.getStyle();

        if (content instanceof PlainTextContent.Literal literal) {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(target), java.util.regex.Pattern.CASE_INSENSITIVE);
            String replaced = pattern.matcher(literal.string()).replaceAll(replacement);
            result.append(Text.literal(replaced).setStyle(style));
        }

        for (Text sibling : current.getSiblings()) {
            appendReplaced(result, sibling, target, replacement);
        }
    }

    public String replaceSymbols(String string) {
        if (string == null) {
            return null;
        }
        return string.replace("\uD83D\uDD25", "@");
    }

    public Text replaceSymbols(Text text) {
        if (text == null) {
            return null;
        }
        return replace(text, "\uD83D\uDD25", "@");
    }

    public String protectedString(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        NameProtect nameProtect = NameProtect.getInstance();
        if (!nameProtect.isEnabled()) {
            return text;
        }

        boolean replaceOwn = nameProtect.shouldReplaceOwnName();
        boolean replaceFriends = nameProtect.shouldReplaceFriends();
        boolean replaceOtherPlayers = nameProtect.shouldReplaceOtherPlayers();
        boolean replaceAnyNames = replaceOwn || replaceFriends || replaceOtherPlayers;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) {
            return text;
        }

        String finalText = text;
        if (replaceAnyNames) {
            String lowerText = text.toLowerCase(Locale.ROOT);

            if (replaceOwn) {
                String ownName = mc.getSession().getUsername();
                String ownNameLower = ownName.toLowerCase(Locale.ROOT);
                if (lowerText.contains(ownNameLower)) {
                    finalText = replaceIgnoreCase(finalText, ownName, nameProtect.getProtectedName());
                    lowerText = finalText.toLowerCase(Locale.ROOT);
                }
            }

            if (replaceFriends) {
                for (String friendName : FriendManager.getInstance().getData()) {
                    if (friendName == null || friendName.isEmpty()) {
                        continue;
                    }
                    String friendLower = friendName.toLowerCase(Locale.ROOT);
                    if (!lowerText.contains(friendLower)) {
                        continue;
                    }

                    finalText = replaceIgnoreCase(finalText, friendName, nameProtect.getProtectedFriendName(friendName));
                    lowerText = finalText.toLowerCase(Locale.ROOT);
                }
            }

            if (replaceOtherPlayers) {
                String replacement = nameProtect.getReplacementNick();
                String ownName = mc.getSession() != null ? mc.getSession().getUsername() : "";
                List<String> otherPlayerNames = collectOtherPlayerNames(mc);
                for (String targetName : otherPlayerNames) {
                    if (!ownName.isEmpty() && targetName.equalsIgnoreCase(ownName)) {
                        continue;
                    }
                    String targetLower = targetName.toLowerCase(Locale.ROOT);
                    if (!lowerText.contains(targetLower)) {
                        continue;
                    }

                    finalText = replaceNicknameOccurrences(finalText, targetName, replacement);
                    lowerText = finalText.toLowerCase(Locale.ROOT);
                }
            }

            finalText = replaceChatSenderName(finalText, mc, nameProtect, replaceOwn, replaceFriends, replaceOtherPlayers);
            finalText = replaceGraczAnnounceNames(finalText, mc, nameProtect, replaceOwn, replaceFriends, replaceOtherPlayers);
        }

        return finalText;
    }

    public Text protectChatText(Text input) {
        if (input == null) {
            return null;
        }

        NameProtect nameProtect = NameProtect.getInstance();
        if (!nameProtect.isEnabled()) {
            return input;
        }

        boolean replaceOwn = nameProtect.shouldReplaceOwnName();
        boolean replaceFriends = nameProtect.shouldReplaceFriends();
        boolean replaceOtherPlayers = nameProtect.shouldReplaceOtherPlayers();
        if (!replaceOwn && !replaceFriends && !replaceOtherPlayers) {
            return input;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) {
            return input;
        }

        String plain = input.getString();
        if (plain == null || plain.isEmpty()) {
            return input;
        }

        String ownName = mc.getSession() != null ? mc.getSession().getUsername() : "";
        LinkedHashSet<String> candidates = new LinkedHashSet<>();

        if (replaceOwn && !ownName.isEmpty()) {
            candidates.add(ownName);
        }
        if (replaceFriends) {
            for (String friendName : FriendManager.getInstance().getData()) {
                if (isValidNickname(friendName)) {
                    candidates.add(friendName);
                }
            }
        }
        if (replaceOtherPlayers) {
            candidates.addAll(collectOtherPlayerNames(mc));
        }
        LinkedHashSet<String> mentionNames = new LinkedHashSet<>(collectMentionNamesFromChat(plain));
        candidates.addAll(mentionNames);

        Text output = input;
        for (String candidate : candidates) {
            if (!isValidNickname(candidate)) {
                continue;
            }

            String replacement = resolveMentionReplacement(candidate, ownName, nameProtect, replaceOwn, replaceFriends, replaceOtherPlayers);
            if ((replacement == null || replacement.equals(candidate))
                    && mentionNames.contains(candidate)
                    && (ownName.isEmpty() || !candidate.equalsIgnoreCase(ownName))) {
                replacement = nameProtect.getReplacementNick();
            }
            if (replacement == null || replacement.equals(candidate)) {
                continue;
            }

            output = replaceNicknameInText(output, candidate, replacement);
        }

        String resultString = output.getString();
        if (plain.equals(resultString)) {
            String fallback = protectedString(plain);
            if (!plain.equals(fallback)) {
                return withStyle(input, fallback);
            }
        }

        return output;
    }

    public Pair<Text, Text> protectScoreboardEntry(Text nameText, Text scoreText) {
        NameProtect nameProtect = NameProtect.getInstance();
        if (!nameProtect.isEnabled()) {
            return new Pair<>(nameText, scoreText);
        }

        if (!nameProtect.shouldReplaceScoreboardRanga()
                && !nameProtect.shouldReplaceScoreboardElo()
                && !nameProtect.shouldReplaceScoreboardKD()
                && !nameProtect.shouldReplaceScoreboardClan()
                && !nameProtect.shouldReplaceScoreboardHearts()
                && !nameProtect.shouldReplaceScoreboardPlayTime()
                && !nameProtect.shouldReplaceScoreboardMoney()
                && !nameProtect.shouldReplaceScoreboardKills()
                && !nameProtect.shouldReplaceScoreboardDeaths()) {
            return new Pair<>(nameText, scoreText);
        }

        ScoreboardEntryResult result = new ScoreboardEntryResult(nameText, scoreText);

        if (nameProtect.shouldReplaceScoreboardRanga()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardRangaReplacement(), "Ranga");
        }
        if (nameProtect.shouldReplaceScoreboardElo()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardEloReplacement(), "ELO");
        }
        if (nameProtect.shouldReplaceScoreboardKD()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardKDReplacement(), "K/D");
        }
        if (nameProtect.shouldReplaceScoreboardClan()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardClanReplacement(), "Klan");
        }
        if (nameProtect.shouldReplaceScoreboardHearts()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardHeartsReplacement(), "Serca");
        }
        if (nameProtect.shouldReplaceScoreboardPlayTime()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardPlayTimeReplacement(), "Czas gry");
        }
        if (nameProtect.shouldReplaceScoreboardMoney()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardMoneyReplacement(), "Pieni\u0105dze", "Pieniadze");
        }
        if (nameProtect.shouldReplaceScoreboardKills()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardKillsReplacement(), "Zab\u00F3jstwa", "Zabojstwa");
        }
        if (nameProtect.shouldReplaceScoreboardDeaths()) {
            result = replaceScoreboardEntryByLabel(result, nameProtect.getScoreboardDeathsReplacement(), "\u015Amierci", "Smierci");
        }

        return new Pair<>(result.name(), result.score());
    }

    private ScoreboardEntryResult replaceScoreboardEntryByLabel(ScoreboardEntryResult result, String replacement, String... labels) {
        String originalName = textToString(result.name());
        for (String label : labels) {
            if (label == null || label.isEmpty() || !containsIgnoreCase(originalName, label)) {
                continue;
            }

            Text replacedName = replaceScoreboardValueInText(result.name(), label, replacement);
            if (!textToString(replacedName).equals(originalName)) {
                return new ScoreboardEntryResult(replacedName, result.score());
            }

            Text replacedScore = replaceScoreTextPreservingStyle(result.score(), replacement, result.name());
            return new ScoreboardEntryResult(result.name(), replacedScore);
        }

        return result;
    }

    private Text replaceScoreboardValueInText(Text source, String label, String replacement) {
        if (source == null || label == null || label.isEmpty()) {
            return source;
        }

        String input = source.getString();
        Pattern pattern = Pattern.compile("(?iu)(" + Pattern.quote(label) + "\\s*:\\s*)([^\\r\\n]+)");
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            return source;
        }

        String adjustedReplacement = replacement == null ? "" : replacement;
        if (!startsWithWhitespace(adjustedReplacement) && shouldInsertSpaceAfterLabel(matcher.group(1))) {
            adjustedReplacement = " " + adjustedReplacement;
        }

        return replaceTextRangePreservingStyles(source, matcher.start(2), matcher.end(2), adjustedReplacement);
    }

    private Text replaceTextRangePreservingStyles(Text source, int replaceStart, int replaceEnd, String replacement) {
        if (source == null) {
            return Text.literal(replacement == null ? "" : replacement);
        }
        if (replacement == null) {
            replacement = "";
        }

        List<TextSegment> segments = collectTextSegments(source);
        if (segments.isEmpty()) {
            return withStyle(source, replacement);
        }

        Style replacementStyle = findStyleForRange(segments, replaceStart, replaceEnd, source.getStyle());
        String sourceString = source.getString();
        String replacedRange = safeSubstring(sourceString, replaceStart, replaceEnd);
        String replacementPayload = buildReplacementPayload(replacedRange, replacement, replacementStyle);
        MutableText result = Text.empty();

        int cursor = 0;
        boolean inserted = false;

        for (TextSegment segment : segments) {
            String segmentText = segment.text();
            int length = segmentText.length();
            int segmentStart = cursor;
            int segmentEnd = cursor + length;

            if (segmentEnd <= replaceStart || segmentStart >= replaceEnd) {
                appendStyledLiteral(result, segmentText, segment.style());
                cursor = segmentEnd;
                continue;
            }

            if (segmentStart < replaceStart) {
                appendStyledLiteral(result, segmentText.substring(0, replaceStart - segmentStart), segment.style());
            }

            if (!inserted) {
                appendStyledLiteral(result, replacementPayload, replacementStyle);
                inserted = true;
            }

            if (segmentEnd > replaceEnd) {
                appendStyledLiteral(result, segmentText.substring(replaceEnd - segmentStart), segment.style());
            }

            cursor = segmentEnd;
        }

        if (!inserted) {
            appendStyledLiteral(result, replacementPayload, replacementStyle);
        }

        return result;
    }

    private String buildReplacementPayload(String replacedRange, String replacement, Style replacementStyle) {
        if (replacement == null) {
            replacement = "";
        }
        if (replacedRange == null) {
            replacedRange = "";
        }

        String leadingWhitespace = extractLeadingWhitespace(replacedRange);
        String payload = replacement;

        if (replacementStyle == null || replacementStyle.isEmpty()) {
            String noWs = replacedRange.substring(Math.min(leadingWhitespace.length(), replacedRange.length()));
            String legacyPrefix = extractLegacyFormattingPrefixFromString(noWs);
            if (!legacyPrefix.isEmpty() && !replacement.startsWith("\u00A7")) {
                payload = legacyPrefix + replacement;
            }
        }

        return leadingWhitespace + payload;
    }

    private String extractLeadingWhitespace(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        int i = 0;
        while (i < value.length() && Character.isWhitespace(value.charAt(i))) {
            i++;
        }
        return value.substring(0, i);
    }

    private String extractLegacyFormattingPrefixFromString(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        Matcher matcher = LEGACY_FORMATTING_PREFIX.matcher(value);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    private String safeSubstring(String value, int start, int end) {
        if (value == null || value.isEmpty()) {
            return "";
        }

        int safeStart = Math.max(0, Math.min(start, value.length()));
        int safeEnd = Math.max(safeStart, Math.min(end, value.length()));
        return value.substring(safeStart, safeEnd);
    }

    private Text replaceWholeTextPreservingStyles(Text source, String replacement) {
        if (source == null) {
            return Text.literal(replacement == null ? "" : replacement);
        }
        if (replacement == null) {
            replacement = "";
        }

        String legacyPrefix = extractLegacyFormattingPrefix(source);
        if (!legacyPrefix.isEmpty()) {
            return Text.literal(legacyPrefix + replacement);
        }

        String original = source.getString();
        return replaceTextRangePreservingStyles(source, 0, original.length(), replacement);
    }

    private Text replaceScoreTextPreservingStyle(Text scoreText, String replacement, Text nameText) {
        if (scoreText == null) {
            return Text.literal(replacement == null ? "" : replacement);
        }
        if (replacement == null) {
            replacement = "";
        }

        String current = scoreText.getString();
        String leadingWhitespace = extractLeadingWhitespace(current);
        String replacementWithSpacing = leadingWhitespace + replacement;
        if (!startsWithWhitespace(replacementWithSpacing) && shouldInsertSpaceBetweenNameAndScore(nameText)) {
            replacementWithSpacing = " " + replacementWithSpacing;
        }

        // Preserve legacy text formatting when score is stored as raw section-sign string.
        String legacyPrefix = extractLegacyFormattingPrefix(scoreText);
        if (!legacyPrefix.isEmpty()) {
            return Text.literal(legacyPrefix + replacementWithSpacing);
        }

        // Preserve explicit structured style if present.
        Style scoreStyle = resolvePreferredStyle(scoreText);
        if (!scoreStyle.isEmpty()) {
            return Text.literal(replacementWithSpacing).setStyle(scoreStyle);
        }

        if (current == null || current.isEmpty()) {
            return replaceWholeTextPreservingStyles(scoreText, replacementWithSpacing);
        }

        // Fallback: replace inside the existing text tree.
        Text replaced = replace(scoreText, current, replacementWithSpacing);
        return replaced == null ? replaceWholeTextPreservingStyles(scoreText, replacementWithSpacing) : replaced;
    }

    private boolean startsWithWhitespace(String value) {
        return value != null && !value.isEmpty() && Character.isWhitespace(value.charAt(0));
    }

    private boolean endsWithWhitespace(String value) {
        return value != null && !value.isEmpty() && Character.isWhitespace(value.charAt(value.length() - 1));
    }

    private boolean shouldInsertSpaceAfterLabel(String labelPrefix) {
        if (labelPrefix == null || labelPrefix.isEmpty()) {
            return false;
        }
        if (endsWithWhitespace(labelPrefix)) {
            return false;
        }

        int i = labelPrefix.length() - 1;
        while (i >= 0 && Character.isWhitespace(labelPrefix.charAt(i))) {
            i--;
        }
        return i >= 0 && labelPrefix.charAt(i) == ':';
    }

    private boolean shouldInsertSpaceBetweenNameAndScore(Text nameText) {
        if (nameText == null) {
            return false;
        }
        String name = nameText.getString();
        if (name == null || name.isEmpty()) {
            return false;
        }

        int i = name.length() - 1;
        while (i >= 0 && Character.isWhitespace(name.charAt(i))) {
            i--;
        }
        return i >= 0 && name.charAt(i) == ':';
    }

    private String extractLegacyFormattingPrefix(Text source) {
        if (source == null) {
            return "";
        }

        TextContent content = source.getContent();
        if (content instanceof PlainTextContent.Literal literal) {
            String value = literal.string();
            if (value != null && !value.isEmpty()) {
                Matcher matcher = LEGACY_FORMATTING_PREFIX.matcher(value);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        }

        for (Text sibling : source.getSiblings()) {
            String prefix = extractLegacyFormattingPrefix(sibling);
            if (!prefix.isEmpty()) {
                return prefix;
            }
        }

        return "";
    }

    private List<TextSegment> collectTextSegments(Text source) {
        List<TextSegment> segments = new ArrayList<>();
        source.visit((style, string) -> {
            if (string != null && !string.isEmpty()) {
                segments.add(new TextSegment(string, style));
            }
            return Optional.empty();
        }, Style.EMPTY);
        return segments;
    }

    private Style findStyleForRange(List<TextSegment> segments, int replaceStart, int replaceEnd, Style fallback) {
        int cursor = 0;
        Style firstOverlap = null;
        Style firstAfter = null;
        Style firstAny = null;

        for (TextSegment segment : segments) {
            int segmentStart = cursor;
            int segmentEnd = cursor + segment.text().length();
            Style style = segment.style();

            if (firstAny == null && style != null && !style.isEmpty()) {
                firstAny = style;
            }
            if (firstOverlap == null && segmentEnd > replaceStart && segmentStart < replaceEnd && style != null && !style.isEmpty()) {
                firstOverlap = style;
            }
            if (firstAfter == null && segmentStart >= replaceEnd && style != null && !style.isEmpty()) {
                firstAfter = style;
            }

            cursor = segmentEnd;
        }

        if (firstOverlap != null) {
            return firstOverlap;
        }
        if (firstAfter != null) {
            return firstAfter;
        }
        if (firstAny != null) {
            return firstAny;
        }
        return fallback == null ? Style.EMPTY : fallback;
    }

    private void appendStyledLiteral(MutableText result, String value, Style style) {
        if (value == null || value.isEmpty()) {
            return;
        }
        Style resolved = style == null ? Style.EMPTY : style;
        result.append(Text.literal(value).setStyle(resolved));
    }

    private String textToString(Text text) {
        return text == null ? "" : text.getString();
    }

    private String replaceChatSenderName(String input, MinecraftClient mc, NameProtect nameProtect, boolean replaceOwn, boolean replaceFriends, boolean replaceOtherPlayers) {
        int colonIndex = input.indexOf(':');
        if (colonIndex <= 0) {
            return input;
        }

        int end = colonIndex - 1;
        while (end >= 0 && Character.isWhitespace(input.charAt(end))) {
            end--;
        }
        if (end < 0) {
            return input;
        }

        int start = end;
        while (start >= 0 && isNicknameChar(input.charAt(start))) {
            start--;
        }
        start++;

        if (start > end) {
            return input;
        }

        String senderName = input.substring(start, end + 1);
        if (senderName.length() < 3 || senderName.length() > 16) {
            return input;
        }

        String replacement = null;
        String ownName = mc.getSession() != null ? mc.getSession().getUsername() : "";
        if (replaceOwn && !ownName.isEmpty() && senderName.equalsIgnoreCase(ownName)) {
            replacement = nameProtect.getProtectedName();
        }

        if (replacement == null && replaceFriends) {
            for (String friendName : FriendManager.getInstance().getData()) {
                if (friendName != null && !friendName.isEmpty() && senderName.equalsIgnoreCase(friendName)) {
                    replacement = nameProtect.getProtectedFriendName(friendName);
                    break;
                }
            }
        }

        if (replacement == null && replaceOtherPlayers) {
            if (!ownName.isEmpty() && senderName.equalsIgnoreCase(ownName)) {
                replacement = null;
            } else {
                boolean knownPlayer = false;
                for (String playerName : collectOtherPlayerNames(mc)) {
                    if (senderName.equalsIgnoreCase(playerName)) {
                        knownPlayer = true;
                        break;
                    }
                }

                if (knownPlayer || containsDigitOrUnderscore(senderName)) {
                    replacement = nameProtect.getReplacementNick();
                }
            }
        }

        if (replacement == null || replacement.equals(senderName)) {
            return input;
        }

        return input.substring(0, start) + replacement + input.substring(end + 1);
    }

    private boolean isNicknameChar(char c) {
        return c == '_' || Character.isDigit(c) || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }

    private boolean isValidNickname(String value) {
        if (value == null) {
            return false;
        }
        int length = value.length();
        if (length < 3 || length > 16) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            if (!isNicknameChar(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean containsDigitOrUnderscore(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '_' || Character.isDigit(c)) {
                return true;
            }
        }
        return false;
    }

    private String replaceScoreboardInfo(String input, NameProtect nameProtect) {
        String output = input;

        if (nameProtect.shouldReplaceScoreboardRanga()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardRangaReplacement(), "Ranga");
        }
        if (nameProtect.shouldReplaceScoreboardElo()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardEloReplacement(), "ELO");
        }
        if (nameProtect.shouldReplaceScoreboardKD()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardKDReplacement(), "K/D");
        }
        if (nameProtect.shouldReplaceScoreboardClan()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardClanReplacement(), "Klan");
        }
        if (nameProtect.shouldReplaceScoreboardHearts()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardHeartsReplacement(), "Serca");
        }
        if (nameProtect.shouldReplaceScoreboardPlayTime()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardPlayTimeReplacement(), "Czas gry");
        }
        if (nameProtect.shouldReplaceScoreboardMoney()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardMoneyReplacement(), "Pieni\u0105dze", "Pieniadze");
        }
        if (nameProtect.shouldReplaceScoreboardKills()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardKillsReplacement(), "Zab\u00F3jstwa", "Zabojstwa");
        }
        if (nameProtect.shouldReplaceScoreboardDeaths()) {
            output = replaceScoreboardValue(output, nameProtect.getScoreboardDeathsReplacement(), "\u015Amierci", "Smierci");
        }

        return output;
    }

    private String replaceScoreboardValue(String input, String replacement, String... labels) {
        if (input == null || input.isEmpty() || replacement == null || labels == null || labels.length == 0) {
            return input;
        }

        for (String label : labels) {
            if (label == null || label.isEmpty()) {
                continue;
            }
            String replaced = replaceScoreboardLine(input, label, replacement);
            if (!replaced.equals(input)) {
                return replaced;
            }
        }

        return input;
    }

    private String replaceScoreboardLine(String input, String label, String replacement) {
        Pattern pattern = Pattern.compile("(?iu)(" + Pattern.quote(label) + "\\s*:\\s*)([^\\r\\n]+)");
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            return input;
        }

        int valueStart = matcher.start(2);
        int valueEnd = matcher.end(2);
        return input.substring(0, valueStart) + replacement + input.substring(valueEnd);
    }

    private Text withStyle(Text source, String content) {
        if (source == null) {
            return Text.literal(content);
        }
        Style style = resolvePreferredStyle(source);
        return Text.literal(content).setStyle(style);
    }

    private Style resolvePreferredStyle(Text source) {
        if (source == null) {
            return Style.EMPTY;
        }

        Style ownStyle = source.getStyle();
        if (!ownStyle.isEmpty()) {
            return ownStyle;
        }

        Style fromChildren = findFirstStyledLiteral(source);
        return fromChildren == null ? ownStyle : fromChildren;
    }

    private Style findFirstStyledLiteral(Text text) {
        if (text == null) {
            return null;
        }

        if (text.getContent() instanceof PlainTextContent.Literal literal) {
            if (!literal.string().isEmpty() && !text.getStyle().isEmpty()) {
                return text.getStyle();
            }
        }

        for (Text sibling : text.getSiblings()) {
            Style style = findFirstStyledLiteral(sibling);
            if (style != null && !style.isEmpty()) {
                return style;
            }
        }

        return null;
    }

    private boolean containsIgnoreCase(String source, String target) {
        if (source == null || target == null || source.isEmpty() || target.isEmpty()) {
            return false;
        }
        return source.toLowerCase(Locale.ROOT).contains(target.toLowerCase(Locale.ROOT));
    }

    private Text replaceNicknameInText(Text input, String target, String replacement) {
        if (input == null || target == null || target.isEmpty() || replacement == null) {
            return input;
        }

        MutableText result = Text.empty().setStyle(input.getStyle());
        appendReplacedNickname(result, input, target, replacement);
        return result;
    }

    private void appendReplacedNickname(MutableText result, Text current, String target, String replacement) {
        TextContent content = current.getContent();
        Style style = current.getStyle();

        if (content instanceof PlainTextContent.Literal literal) {
            Pattern pattern = Pattern.compile("(?iu)(?<![A-Za-z0-9_])" + Pattern.quote(target) + "(?![A-Za-z0-9_])");
            String replaced = pattern.matcher(literal.string()).replaceAll(Matcher.quoteReplacement(replacement));
            result.append(Text.literal(replaced).setStyle(style));
        }

        for (Text sibling : current.getSiblings()) {
            appendReplacedNickname(result, sibling, target, replacement);
        }
    }

    private record ScoreboardEntryResult(Text name, Text score) {
    }

    private record TextSegment(String text, Style style) {
    }

    private String replaceIgnoreCase(String input, String target, String replacement) {
        if (input == null || target == null || target.isEmpty() || replacement == null) {
            return input;
        }

        String lowerInput = input.toLowerCase(Locale.ROOT);
        String lowerTarget = target.toLowerCase(Locale.ROOT);
        int targetLength = target.length();
        int index = lowerInput.indexOf(lowerTarget);
        if (index < 0) {
            return input;
        }

        StringBuilder result = new StringBuilder(input.length() + Math.max(0, replacement.length() - targetLength) * 4);
        int start = 0;
        while (index >= 0) {
            result.append(input, start, index);
            result.append(replacement);
            start = index + targetLength;
            index = lowerInput.indexOf(lowerTarget, start);
        }
        result.append(input, start, input.length());
        return result.toString();
    }

    private String replaceNicknameOccurrences(String input, String targetName, String replacement) {
        if (input == null || input.isEmpty() || targetName == null || targetName.isEmpty() || replacement == null) {
            return input;
        }
        if (!isValidNickname(targetName)) {
            return input;
        }

        Pattern boundedPattern = Pattern.compile("(?iu)(^|[^A-Za-z0-9_]|\\u00A7[0-9A-FK-ORa-fk-or])(" + Pattern.quote(targetName) + ")(?![A-Za-z0-9_])");
        Matcher matcher = boundedPattern.matcher(input);
        StringBuilder result = new StringBuilder(input.length());
        boolean changed = false;

        while (matcher.find()) {
            changed = true;
            String prefix = matcher.group(1);
            String repl = Matcher.quoteReplacement(prefix + replacement);
            matcher.appendReplacement(result, repl);
        }
        matcher.appendTail(result);

        if (changed) {
            return result.toString();
        }

        // Fallback for edge-cases with unusual formatting sequences.
        return replaceIgnoreCase(input, targetName, replacement);
    }

    private String replaceGraczAnnounceNames(String input, MinecraftClient mc, NameProtect nameProtect, boolean replaceOwn, boolean replaceFriends, boolean replaceOtherPlayers) {
        String output = replaceNamesByPattern(input, CHAT_GRACZ_PATTERN, mc, nameProtect, replaceOwn, replaceFriends, replaceOtherPlayers);
        output = replaceNamesByPattern(output, CHAT_KILL_VICTIM_PATTERN, mc, nameProtect, replaceOwn, replaceFriends, replaceOtherPlayers);
        return output;
    }

    private String replaceNamesByPattern(String input, Pattern pattern, MinecraftClient mc, NameProtect nameProtect, boolean replaceOwn, boolean replaceFriends, boolean replaceOtherPlayers) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        Matcher matcher = pattern.matcher(input);
        StringBuilder result = new StringBuilder(input.length());
        int last = 0;
        boolean changed = false;
        String ownName = mc.getSession() != null ? mc.getSession().getUsername() : "";

        while (matcher.find()) {
            String playerName = matcher.group(2);
            String replacement = resolveMentionReplacement(playerName, ownName, nameProtect, replaceOwn, replaceFriends, replaceOtherPlayers);
            if (replacement == null || replacement.equals(playerName)) {
                continue;
            }

            changed = true;
            result.append(input, last, matcher.start(2));
            result.append(replacement);
            last = matcher.end(2);
        }

        if (!changed) {
            return input;
        }

        result.append(input, last, input.length());
        return result.toString();
    }

    private List<String> collectMentionNamesFromChat(String input) {
        if (input == null || input.isEmpty()) {
            return List.of();
        }

        LinkedHashSet<String> names = new LinkedHashSet<>();
        addPatternMatches(names, CHAT_GRACZ_PATTERN, input);
        addPatternMatches(names, CHAT_KILL_VICTIM_PATTERN, input);
        return List.copyOf(names);
    }

    private void addPatternMatches(LinkedHashSet<String> names, Pattern pattern, String input) {
        Matcher matcher = pattern.matcher(input);
        while (matcher.find()) {
            String value = matcher.group(2);
            if (isValidNickname(value)) {
                names.add(value);
            }
        }
    }

    private String resolveMentionReplacement(String playerName, String ownName, NameProtect nameProtect, boolean replaceOwn, boolean replaceFriends, boolean replaceOtherPlayers) {
        if (playerName == null || playerName.isEmpty()) {
            return null;
        }

        if (!ownName.isEmpty() && playerName.equalsIgnoreCase(ownName)) {
            return replaceOwn ? nameProtect.getProtectedName() : null;
        }

        if (replaceFriends && FriendManager.getInstance().contains(playerName)) {
            return nameProtect.getProtectedFriendName(playerName);
        }

        if (replaceOtherPlayers) {
            return nameProtect.getReplacementNick();
        }

        return null;
    }

    private List<String> collectOtherPlayerNames(MinecraftClient mc) {
        String ownName = mc.getSession() != null ? mc.getSession().getUsername() : "";
        long now = System.currentTimeMillis();
        if (now - otherNamesCacheTime < OTHER_NAMES_CACHE_MS && ownName.equals(otherNamesCacheSessionName)) {
            return otherNamesCache;
        }

        LinkedHashSet<String> names = new LinkedHashSet<>();

        if (mc.world != null) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == null || player == mc.player) {
                    continue;
                }
                addOtherName(names, player.getGameProfile().getName(), ownName);
            }

            if (mc.world.getScoreboard() != null) {
                for (Team team : mc.world.getScoreboard().getTeams()) {
                    for (String playerName : team.getPlayerList()) {
                        addOtherName(names, playerName, ownName);
                    }
                }

                // Covers sidebar entries / players that may be absent from loaded world entities.
                try {
                    Method getKnownPlayersMethod = mc.world.getScoreboard().getClass().getMethod("getKnownPlayers");
                    Object knownPlayersObject = getKnownPlayersMethod.invoke(mc.world.getScoreboard());
                    if (knownPlayersObject instanceof Collection<?> knownPlayers) {
                        for (Object knownPlayer : knownPlayers) {
                            if (knownPlayer instanceof String playerName) {
                                addOtherName(names, playerName, ownName);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        if (mc.getNetworkHandler() != null) {
            for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
                if (entry == null || entry.getProfile() == null) {
                    continue;
                }
                addOtherName(names, entry.getProfile().getName(), ownName);
            }
        }

        otherNamesCache = List.copyOf(names);
        otherNamesCacheSessionName = ownName;
        otherNamesCacheTime = now;
        return otherNamesCache;
    }

    private void addOtherName(LinkedHashSet<String> names, String name, String ownName) {
        if (name == null) {
            return;
        }

        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        if (!isValidNickname(trimmed)) {
            return;
        }

        if (ownName != null && !ownName.isEmpty() && trimmed.equalsIgnoreCase(ownName)) {
            return;
        }

        names.add(trimmed);
    }
}



