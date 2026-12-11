package markdown;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.regex.Pattern;

public class MdIndexer {

    static final String INDEX_NAME = "index.md";
    static final String BACK_START = "<!-- mdindex-back-start -->";
    static final String BACK_END   = "<!-- mdindex-back-end -->";

    // مارکرهای خودمان را پیدا و حذف می‌کند (به‌همراه خطوط خالی اطراف)
    static final Pattern BACK_PATTERN = Pattern.compile(
            "(?s)\\R*" + Pattern.quote(BACK_START) + ".*?" + Pattern.quote(BACK_END) + "\\R*");

    public static void main(String[] args) throws IOException {
        Path root = Paths.get(args.length > 0 ? args[0] : ".")
                .toAbsolutePath().normalize();

        // ۱) ساخت درخت بر اساس فایل‌های md موجود
        DirNode rootNode = new DirNode(root);
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                if (!dir.equals(root) && dir.getFileName().toString().startsWith(".")) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String name = file.getFileName().toString();
                if (!name.toLowerCase().endsWith(".md")) return FileVisitResult.CONTINUE;
                if (name.equals(INDEX_NAME)) return FileVisitResult.CONTINUE;
                DirNode node = rootNode.getOrCreate(file.getParent());
                if (node != null) node.files.add(file);
                return FileVisitResult.CONTINUE;
            }
        });

        // ۲) لینک برگشت را در همه‌ی فایل‌ها (به‌صورت idempotent) اعمال کن
        int[] backCount = {0};
        addBackLinks(rootNode, backCount);
        System.out.println("🔗 لینک برگشت در " + backCount[0] + " فایل بررسی/به‌روز شد.");

        // ۳) ساخت index.md در هر پوشه
        // ۳) ساخت index.md در هر پوشه
        int[] idxCount = {0};
        List<Path> indexFiles = new ArrayList<>();
        writeIndices(rootNode, root, idxCount, indexFiles);
        System.out.println("✅ " + idxCount[0] + " فایل index.md ساخته شد.");

// ۴) چک کن git این فایل‌ها را ignore نکرده باشد
        checkGitIgnore(root, indexFiles);   // ← دقیقاً همین‌جا
        }

    /* ---------- درخت ---------- */
    static class DirNode {
        final Path path;
        final Map<String, DirNode> subDirs = new TreeMap<>();
        final List<Path> files = new ArrayList<>();

        DirNode(Path path) { this.path = path; }

        DirNode getOrCreate(Path target) {
            if (path.equals(target)) return this;
            Path rel;
            try { rel = path.relativize(target); }
            catch (IllegalArgumentException e) { return null; }
            if (rel.getNameCount() == 0) return this;
            String first = rel.getName(0).toString();
            DirNode child = subDirs.computeIfAbsent(first, k -> new DirNode(path.resolve(k)));
            return child.getOrCreate(target);
        }

        boolean hasContent() {
            if (!files.isEmpty()) return true;
            for (DirNode c : subDirs.values()) if (c.hasContent()) return true;
            return false;
        }
    }

    /* ---------- لینک برگشت ---------- */
    static void addBackLinks(DirNode node, int[] count) throws IOException {
        for (Path f : node.files) {
            addBackLinkToFile(f);
            count[0]++;
        }
        for (DirNode c : node.subDirs.values()) addBackLinks(c, count);
    }

    static void addBackLinkToFile(Path file) throws IOException {
        String content = Files.readString(file, StandardCharsets.UTF_8);
        String nl = content.contains("\r\n") ? "\r\n" : "\n";

        // ۱) حذف بلوک قبلی (اگر از اجرای قبلی وجود دارد)
        String stripped = BACK_PATTERN.matcher(content).replaceAll("");

        // ۲) حذف فاصله/خط‌های انتهایی تا با هر بار اجرا انبار نشوند
        stripped = stripped.replaceAll("\\s+\\z", "");

        // ۳) ساخت بلوک جدید (همیشه با همان ساختار ثابت)
        String blockBody = BACK_START + nl
                + "[⬅ بازگشت به فهرست](index.md)" + nl
                + BACK_END;

        String result = stripped.isEmpty()
                ? blockBody + nl
                : stripped + nl + nl + blockBody + nl;

        // ۴) فقط اگر واقعاً تغییر کرده بنویس (idempotent واقعی)
        if (!result.equals(content)) {
            Files.writeString(file, result, StandardCharsets.UTF_8);
        }
    }

    /* ---------- رندر index.md ---------- */
    static void writeIndices(DirNode node, Path root, int[] count, List<Path> collected) throws IOException {
        if (!node.hasContent()) return;

        String title = node.path.getFileName() != null
                ? node.path.getFileName().toString()
                : node.path.toString();

        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(title).append("\n\n");

        if (!node.path.equals(root)) {
            sb.append("[⬅ بازگشت](../").append(INDEX_NAME).append(")\n\n");
        }

        List<DirNode> childDirs = new ArrayList<>();
        for (DirNode c : node.subDirs.values()) if (c.hasContent()) childDirs.add(c);

        if (!childDirs.isEmpty()) {
            sb.append("## 📁 زیرپوشه‌ها\n\n");
            for (DirNode c : childDirs) {
                String name = c.path.getFileName().toString();
                sb.append("- [").append(name).append("](")
                  .append(encode(name)).append("/").append(INDEX_NAME).append(")\n");
            }
            sb.append("\n");
        }

        if (!node.files.isEmpty()) {
            node.files.sort(Comparator.comparing(p -> p.getFileName().toString()));
            sb.append("## 📄 فایل‌ها\n\n");
            for (Path f : node.files) {
                String label = firstSentence(f);
                String link  = encode(f.getFileName().toString());
                if (isPersian(label)) {
                    sb.append("\n <div dir=\"rtl\" style=\"text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;\">\n\n")
                            .append("[").append(label).append("](").append(link).append(")")
                            .append("\n\n</div>\n\n");
                } else {
                    sb.append("- [").append(label).append("](").append(link).append(")\n");
                }
            }
            sb.append("\n");
        }

        Files.writeString(node.path.resolve(INDEX_NAME), sb.toString(), StandardCharsets.UTF_8);
        count[0]++;
        collected.add(node.path.resolve(INDEX_NAME));
        for (DirNode c : childDirs) writeIndices(c, root, count, collected);

    }

    private static String encode(String s) { return s.replace(" ", "%20"); }

    private static String stripMd(String name) {
        return name.toLowerCase().endsWith(".md")
                ? name.substring(0, name.length() - 3)
                : name;
    }
    /** بررسی می‌کند آیا index.md های ساخته‌شده توسط git ignore شده‌اند یا نه */
    static void checkGitIgnore(Path root, List<Path> indexFiles) {
        if (indexFiles.isEmpty()) return;

        // ۱) آیا اصلاً داخل یک مخزن git هستیم؟
        try {
            ProcessBuilder pb = new ProcessBuilder("git", "rev-parse", "--show-toplevel")
                    .directory(root.toFile())
                    .redirectErrorStream(true);
            Process p = pb.start();
            String repoRootStr = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            if (p.waitFor() != 0 || repoRootStr.isEmpty()) {
                System.out.println("ℹ️  پوشه داخل مخزن git نیست — بررسی ignore انجام نشد.");
                return;
            }
            Path repoRoot = Paths.get(repoRootStr).toAbsolutePath().normalize();

            // ۲) مسیرها را نسبت به ریشه‌ی مخزن بساز
            List<String> relPaths = new ArrayList<>();
            for (Path f : indexFiles) {
                relPaths.add(repoRoot.relativize(f.toAbsolutePath().normalize())
                        .toString().replace('\\', '/'));
            }

            // ۳) همه را یک‌جا به git check-ignore بده (سریع، حتی برای هزاران فایل)
            ProcessBuilder pb2 = new ProcessBuilder("git", "check-ignore", "-v", "--stdin")
                    .directory(repoRoot.toFile())
                    .redirectErrorStream(true);
            Process p2 = pb2.start();
            try (var out = p2.getOutputStream()) {
                out.write(String.join("\n", relPaths).getBytes(StandardCharsets.UTF_8));
            }
            String result = new String(p2.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            int code = p2.waitFor();

            // exit code: 0 → حداقل یکی ignored است، 1 → هیچ‌کدام، 128 → خطا
            if (code == 0 && !result.isEmpty()) {
                System.out.println("⚠️  بعضی index.md ها توسط git ignore شده‌اند:");
                System.out.println(result);
                System.out.println("   → .gitignore را اصلاح کن یا: git add -f <path>");
            } else if (code == 1) {
                System.out.println("✅ index.md ها ignore نشده‌اند و قابل git add هستند.");
            } else {
                System.out.println("ℹ️  git check-ignore خروجی نامنتظره داد (code=" + code + ").");
            }
        } catch (Exception e) {
            System.out.println("ℹ️  بررسی git انجام نشد: " + e.getMessage());
        }
    }

    /**
     * اولین جمله‌ی فایل را برای استفاده به‌عنوان برچسب لینک برمی‌گرداند.
     * - YAML frontmatter حذف می‌شود
     * - تگ‌های HTML ابتدای فایل (مثل <div>) نادیده گرفته می‌شوند
     * - مارکرهای heading (#)، blockquote (>), list (- * +)، تصویر (![]())
     * - بلوک back-link خودمان هم حذف می‌شود
     * - اگر جمله‌ای پیدا نشد، به نام فایل (بدون .md) برمی‌گردد
     */
    static String firstSentence(Path file) {
        String fallback = stripMd(file.getFileName().toString());
        String content;
        try {
            content = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return fallback;
        }
        if (content.isBlank()) return fallback;

        String text = content;

        // 1) حذف YAML frontmatter
        if (text.startsWith("---")) {
            int end = text.indexOf("\n---", 3);
            if (end >= 0) text = text.substring(end + 4);
        }

        // 2) حذف بلوک back-link (که در انتهای فایل است ولی محض احتیاط)
        text = BACK_PATTERN.matcher(text).replaceAll("");

        // 3) رد کردن نویز ابتدای متن
        int i = skipLeadingNoise(text);
        int n = text.length();
        if (i >= n) return fallback;

        // 4) پیدا کردن اولین جمله (تا نقطه/علامت تعجب/سوال یا انتهای خط)
        String terminators = ".!?؟。";
        int start = i, end = i;
        int maxLen = 100; // برای جلوگیری از برچسب‌های خیلی بلند
        while (end < n && (end - start) < maxLen) {
            char c = text.charAt(end);
            if (c == '\n') break;
            if (terminators.indexOf(c) >= 0) { end++; break; }
            end++;
        }

        String result = text.substring(start, end).trim();

        // حذف تگ‌های HTML باقی‌مانده داخل جمله (مثل </span>)
        result = result.replaceAll("</?[a-zA-Z][^>]*>", "").trim();

        if (result.isEmpty()) return fallback;

        // بریدن اگر خیلی بلند بود
        if (result.length() > maxLen) {
            result = result.substring(0, maxLen).trim() + "…";
        }

        // escape کاراکترهایی که لینک markdown را می‌شکنند
        result = result.replace("[", "\\[").replace("]", "\\]");

        return result;
    }

    /** ایندکس اولین کاراکترِ معنادار متن را برمی‌گرداند و نویز ابتدای متن را رد می‌کند. */
    private static int skipLeadingNoise(String text) {
        int i = 0, n = text.length();
        while (i < n) {
            char c = text.charAt(i);

            if (Character.isWhitespace(c)) { i++; continue; }

            // تگ HTML: <tag ...> یا </tag>
            if (c == '<') {
                int close = text.indexOf('>', i);
                if (close < 0) return i;
                i = close + 1;
                continue;
            }

            // heading: #، ##، ...
            if (c == '#') {
                while (i < n && text.charAt(i) == '#') i++;
                if (i < n && text.charAt(i) == ' ') i++;
                continue;
            }

            // blockquote: > text
            if (c == '>') { i++; continue; }

            // تصویر: ![alt](url)
            if (c == '!' && i + 1 < n && text.charAt(i + 1) == '[') {
                int close = text.indexOf(')', i);
                if (close >= 0) { i = close + 1; continue; }
            }

            // خط افقی: --- / *** / ___  (سه تا یا بیشتر، تنها در خط)
            if (c == '-' || c == '*' || c == '_') {
                int j = i;
                while (j < n && text.charAt(j) == c) j++;
                if (j - i >= 3 && (j >= n || text.charAt(j) == '\n')) {
                    i = j;
                    continue;
                }
            }

            // list marker: "- item" / "* item" / "+ item"
            if ((c == '-' || c == '*' || c == '+') && i + 1 < n && text.charAt(i + 1) == ' ') {
                i += 2;
                continue;
            }

            return i;
        }
        return i;
    }

    /** آیا رشته حداقل یک حرف در بازه‌ی عربی/فارسی دارد؟ */
    static boolean isPersian(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0600' && c <= '\u06FF') return true;
        }
        return false;
    }
}