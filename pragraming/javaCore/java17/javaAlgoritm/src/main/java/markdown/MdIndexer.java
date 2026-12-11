package markdown;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

public class MdIndexer {

    static final String INDEX_NAME = "index.md";

    public static void main(String[] args) throws IOException {
        Path root = Paths.get(args.length > 0 ? args[0] : ".")
                .toAbsolutePath().normalize();

        // ۱) ساخت درخت پوشه‌ها فقط بر اساس فایل‌های md موجود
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

        // ۲) نوشتن index.md برای هر پوشه‌ای که محتوا دارد
        int[] count = {0};
        writeIndices(rootNode, root, count);

        System.out.println("✅ " + count[0] + " فایل index.md ساخته شد.");
    }

    /* ---------- ساختار درخت ---------- */
    static class DirNode {
        final Path path;
        final Map<String, DirNode> subDirs = new TreeMap<>();
        final List<Path> files = new ArrayList<>();

        DirNode(Path path) { this.path = path; }

        /** پیدا کردن/ساختن نودِ مربوط به مسیر مطلق target */
        DirNode getOrCreate(Path target) {
            if (path.equals(target)) return this;
            Path rel;
            try { rel = path.relativize(target); }
            catch (IllegalArgumentException e) { return null; }
            if (rel.getNameCount() == 0) return this;

            String first = rel.getName(0).toString();
            DirNode child = subDirs.computeIfAbsent(first,
                    k -> new DirNode(path.resolve(k)));
            return child.getOrCreate(target);
        }

        /** آیا این پوشه (یا زیرشاخه‌هایش) اصلاً فایل md دارد؟ */
        boolean hasContent() {
            if (!files.isEmpty()) return true;
            for (DirNode c : subDirs.values()) if (c.hasContent()) return true;
            return false;
        }
    }

    /* ---------- رندر index.md ---------- */
    static void writeIndices(DirNode node, Path root, int[] count) throws IOException {
        if (!node.hasContent()) return;

        String title = node.path.getFileName() != null
                ? node.path.getFileName().toString()
                : node.path.toString();

        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(title).append("\n\n");

        // لینک بازگشت به والد (فقط برای پوشه‌های غیرریشه)
        if (!node.path.equals(root)) {
            sb.append("[⬅ بازگشت](../").append(INDEX_NAME).append(")\n\n");
        }

        // زیرپوشه‌ها (فقط آن‌هایی که محتوا دارند)
        List<DirNode> childDirs = new ArrayList<>();
        for (DirNode c : node.subDirs.values()) if (c.hasContent()) childDirs.add(c);

        if (!childDirs.isEmpty()) {
            sb.append("## 📁 زیرپوشه‌ها\n\n");
            for (DirNode c : childDirs) {
                String name = c.path.getFileName().toString();
                String link = encode(name) + "/" + INDEX_NAME;
                sb.append("- [").append(name).append("](").append(link).append(")\n");
            }
            sb.append("\n");
        }

        // فایل‌های md مستقیم همین پوشه
        if (!node.files.isEmpty()) {
            node.files.sort(Comparator.comparing(p -> p.getFileName().toString()));
            sb.append("## 📄 فایل‌ها\n\n");
            for (Path f : node.files) {
                String label = stripMd(f.getFileName().toString());
                String link = encode(f.getFileName().toString());
                sb.append("- [").append(label).append("](").append(link).append(")\n");
            }
            sb.append("\n");
        }

        Files.writeString(node.path.resolve(INDEX_NAME), sb.toString(), StandardCharsets.UTF_8);
        count[0]++;

        for (DirNode c : childDirs) writeIndices(c, root, count);
    }

    private static String encode(String s) { return s.replace(" ", "%20"); }

    private static String stripMd(String name) {
        return name.toLowerCase().endsWith(".md")
                ? name.substring(0, name.length() - 3)
                : name;
    }
}