package markdown;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownListFixer {
    public static void main(String[] args) {
        // مسیر فایل ورودی و خروجی
        Path inputPath = Paths.get("Pasted text.txt");
        Path outputPath = Paths.get("Fixed_Markdown.md");

        try {
            // خواندن تمام خطوط فایل با انکودینگ UTF-8
            List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);
            StringBuilder result = new StringBuilder();

            // الگوی تشخیص لیست مارک‌داون (فاصله‌های ابتدای خط + کاراکتر لیست + فاصله + متن)
            Pattern listPattern = Pattern.compile("^(\\s*)([-*+])\\s+(.*)$");

            for (String line : lines) {
                // حذف کاراکترهای کنترلی RTL و LTR از ابتدای خط
                String cleanLine = line.replaceAll("^[\\u200E\\u200F]+", "");

                Matcher matcher = listPattern.matcher(cleanLine);

                if (matcher.find()) {
                    String indent = matcher.group(1); // فاصله‌های ابتدای خط (تو رفتگی)
                    String content = matcher.group(3); // متن اصلی

                    // اضافه کردن \u200E برای اجبار کاراکتر "-" به سمت چپ (حل مشکل چپ‌چین شدن)
                    result.append("\u200E")
                          .append(indent)
                          .append("- ")
                          .append(content)
                          .append("\n");
                } else {
                    // اگر خط لیست نبود، همان‌طور که هست (با پاکسازی کاراکترهای مخفی) نوشته می‌شود
                    result.append(cleanLine).append("\n");
                }
            }

            // ذخیره فایل خروجی
            Files.write(outputPath, result.toString().getBytes(StandardCharsets.UTF_8));
            System.out.println("فایل با موفقیت اصلاح شد. خروجی در: " + outputPath.toAbsolutePath());

        } catch (IOException e) {
            System.err.println("خطا در پردازش فایل: " + e.getMessage());
        }
    }
}