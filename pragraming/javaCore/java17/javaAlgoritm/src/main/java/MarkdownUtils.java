import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownUtils {

    public static String fixMarkdownLists(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // 1. تبدیل فاصله‌های نامرئی Word (NBSP) و Tab به فاصله استاندارد (Space)
        String text = input.replace('\u00A0', ' ')
                           .replace('\t', ' ');

        // 2. حذف کامل تمام کاراکترهای مخفی جهت‌دهی (RTL/LTR Marks) که Word تزریق می‌کند
        // این کار باعث می‌شود علامت - به طور طبیعی در سمت چپ تثبیت شود
        text = text.replaceAll("[\\u200E\\u200F\\u202A\\u202B\\u202C\\u202D\\u202E\\u2066\\u2067\\u2068\\u2069]", "");

        // 3. جداسازی خطوط (با حفظ خطوط خالی)
        String[] lines = text.split("\\r?\\n", -1);
        StringBuilder result = new StringBuilder();

        // 4. الگوی تشخیص لیست: تو رفتگی‌ها + علامت لیست + فاصله + متن
        Pattern listPattern = Pattern.compile("^(\\s*)([-*+])\\s+(.*)$");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            Matcher matcher = listPattern.matcher(line);

            if (matcher.find()) {
                String indent = matcher.group(1); // فاصله‌های ابتدای خط (برای حفظ تو در تو بودن)
                String content = matcher.group(3); // متن اصلی

                // بازسازی خط: فاصله‌ها + "- " + متن
                // چون تمام کاراکترهای مخفی حذف شده‌اند، این خط به درستی به عنوان لیست رندر می‌شود
                result.append(indent)
                      .append("- ")
                      .append(content.trim());
            } else {
                // اگر خط لیست نبود، همان‌طور که هست نوشته می‌شود
                result.append(line);
            }

            // اضافه کردن خط جدید (به جز خط آخر)
            if (i < lines.length - 1) {
                result.append("\n");
            }
        }

        return result.toString();
    }

    public static void main(String[] args) {
        // تست با شبیه‌سازی متن Word
        String rawText = "- مورد اول:\n" +
                         "  - مورد تو در تو سطح ۱\n" +
                         "    - مورد تو در تو سطح ۲\n" +
                         "  * مورد دیگر سطح ۱\n" +
                         "یک پاراگراف ساده";

        System.out.println(fixMarkdownLists(rawText));
    }
}