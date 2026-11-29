package com.xx.UI.complex.textArea.view;

/**
 * 轻量括号匹配工具。当前用于同一行内的 ()[]{} 高亮，
 * 会跳过字符串、行注释和块注释中的括号。
 */
public final class BracketMatcher {
    private BracketMatcher() {
    }

    /**
     * 在单行文本中查找光标附近的括号及其配对括号。
     *
     * @param line        行文本
     * @param caretOffset 光标在行内的偏移
     * @return 长度为 2 的数组 {当前括号位置, 配对括号位置}；未找到返回 null
     */
    public static int[] findMatchInLine(String line, int caretOffset) {
        if (line == null || line.isEmpty()) return null;
        int[] candidate = pickCandidate(line, caretOffset);
        if (candidate == null) return null;
        int index = candidate[0];
        boolean[] code = computeCodeMask(line);

        char bracket = line.charAt(index);
        if (!code[index]) return null;
        char pair = pairOf(bracket);
        if (pair == 0) return null;

        int step = isOpen(bracket) ? 1 : -1;
        int depth = 0;
        for (int i = index; i >= 0 && i < line.length(); i += step) {
            if (!code[i]) continue;
            char c = line.charAt(i);
            if (c == bracket) depth++;
            else if (c == pair) {
                depth--;
                if (depth == 0) {
                    return new int[]{index, i};
                }
            }
        }
        return null;
    }

    private static int[] pickCandidate(String line, int caretOffset) {
        int offset = Math.max(0, Math.min(caretOffset, line.length()));
        if (offset < line.length() && isBracket(line.charAt(offset))) {
            return new int[]{offset};
        }
        // 光标在括号后面时，优先匹配光标前一个字符（IDEA 行为）
        if (offset > 0 && isBracket(line.charAt(offset - 1))) {
            return new int[]{offset - 1};
        }
        return null;
    }

    private static boolean[] computeCodeMask(String line) {
        boolean[] code = new boolean[line.length()];
        int state = 0; // 0 normal, 1 in '...', 2 in "...", 3 line comment, 4 block comment
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            char next = i + 1 < line.length() ? line.charAt(i + 1) : '\0';
            switch (state) {
                case 0 -> {
                    if (c == '/' && next == '/') state = 3;
                    else if (c == '/' && next == '*') state = 4;
                    else if (c == '\'') state = 1;
                    else if (c == '"') state = 2;
                    else code[i] = true;
                }
                case 1 -> {
                    if (c == '\\' && i + 1 < line.length()) {
                        i++;
                        continue;
                    }
                    if (c == '\'') state = 0;
                }
                case 2 -> {
                    if (c == '\\' && i + 1 < line.length()) {
                        i++;
                        continue;
                    }
                    if (c == '"') state = 0;
                }
                case 3 -> {
                    // 行注释一直持续到行尾
                }
                case 4 -> {
                    if (c == '*' && next == '/') {
                        state = 0;
                        i++;
                    }
                }
                default -> {
                }
            }
        }
        return code;
    }

    private static boolean isBracket(char c) {
        return c == '(' || c == ')' || c == '[' || c == ']' || c == '{' || c == '}';
    }

    private static boolean isOpen(char c) {
        return c == '(' || c == '[' || c == '{';
    }

    private static char pairOf(char c) {
        return switch (c) {
            case '(' -> ')';
            case ')' -> '(';
            case '[' -> ']';
            case ']' -> '[';
            case '{' -> '}';
            case '}' -> '{';
            default -> 0;
        };
    }
}
