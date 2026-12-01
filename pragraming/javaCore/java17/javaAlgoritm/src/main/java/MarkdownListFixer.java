import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownListFixer {

    /**
     * این تابع متن را اصلاح می‌کند تا علامت - در سمت چپ قرار گیرد 
     * و ساختار لیست‌های تو در تو حفظ شود (بدون افزودن LRM)
     */
    public static String fixMarkdownLists(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // 1. تبدیل فاصله‌های نامرئی Word (NBSP) به فاصله استاندارد
        String text = input.replace('\u00A0', ' ');

        // 2. حذف تمام کاراکترهای مخفی جهت‌دهی (RTL/LTR) که Word تزریق می‌کند
        // این کاراکترها باعث می‌شوند علامت - به سمت راست پرتاب شود
        text = text.replaceAll("[\\u200E\\u200F\\u202A\\u202B\\u202C\\u202D\\u202E\\u2066\\u2067\\u2068\\u2069]", "");
        text= text.replace("-     ", "");

        // 3. جداسازی خطوط
        String[] lines = text.split("\\r?\\n", -1);
        StringBuilder result = new StringBuilder();

        // 4. الگوی تشخیص لیست: تو رفتگی‌ها + علامت لیست + فاصله + متن
        Pattern pattern = Pattern.compile("^(\\s*)([-*+])\\s*(.*)$");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            Matcher matcher = pattern.matcher(line);

            if (matcher.find()) {
                String indent = matcher.group(1); // حفظ دقیق فاصله‌های ابتدای خط
                String content = matcher.group(3); // متن اصلی

                // 5. بازسازی خط: فاصله‌ها + "- " + متن
                // چون کاراکترهای مخفی حذف شده‌اند، مارک‌داون علامت - را در سمت چپ تثبیت می‌کند
                result.append(indent)
                      .append("- ")
                      .append(content.trim());

            } else {
                result.append(line);
            }

            // اضافه کردن خط جدید به جز خط آخر
            if (i < lines.length - 1) {
                result.append("\n");
            }
        }

        return result.toString();
    }

    public static void main(String[] args) {
        String wrongText = "      - در صورتی که مشکلی در فراخوانی متد...\n" +
                           "      - در صورتی که getPersonIdentityInfo...\n" +
                           "- متد PCAS-Service.findCaseByNin...\n" +
                           "      - در صورتی که مشکلی...";
                           
        System.out.println(fixMarkdownLists(wrongText));
    }

    public static String fixMarkdownSpaces(String text) {

        while (text.matches("(?s).*")) {
            String updated = text.replaceAll("- {6,}", "-     ");

            if (updated.equals(text)) {
                break;
            }

            text = updated;
        }

        return text;
    }

    public static String reduceLeadingSpaces(String text) {

        String[] lines = text.split("\\R", -1);

        for (int i = 0; i < lines.length; i++) {

            int spaces = 0;

            // Count leading spaces
            while (spaces < lines[i].length() && lines[i].charAt(spaces) == ' ') {
                spaces++;
            }

            // If more than 5 spaces, remove 5 at a time
            while (spaces > 3) {
                lines[i] = lines[i].substring(3);
                spaces -= 3;
            }
        }

        return String.join("\n", lines);
    }
}