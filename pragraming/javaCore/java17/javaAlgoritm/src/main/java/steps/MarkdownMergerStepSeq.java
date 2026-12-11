package steps;

import markdown.MarkdownToHtmlConverter;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MarkdownMergerStepSeq {

    // <img src="...">  (هم " و هم ')
    private static final Pattern HTML_IMG = Pattern.compile(
            "(<img\\b[^>]*?\\bsrc\\s*=\\s*)([\"'])([^\"']+)\\2",
            Pattern.CASE_INSENSITIVE);

    // ![alt](url)  و  ![alt](url "title")
    private static final Pattern MD_IMG = Pattern.compile(
            "(!\\[[^\\]]*\\]\\()([^)\\s]+)((?:\\s+\"[^\"]*\")?\\))");

    public static void main(String[] args) {
        try (var scanner = new Scanner(System.in)) {
            String htmlName = args[0];
            int x = Integer.parseInt(htmlName.split("-")[0]);
            int y = Integer.parseInt(htmlName.split("-")[1]);

            ArrayList<String> step0 = getStep0(x, y);

            generateHtml(htmlName, step0);
        } catch (Exception e) {
            System.err.println("خطایی رخ داد: " + e.getMessage());
        }
    }

    private static ArrayList<String>    getStep0(int x, int y) throws IOException {

        ArrayList<String> step0 = getStep10(x, y, "step0.properties");
      
        for (int i = 0; i <11 ; i++) {
            step0.addAll(getStep0(x-i-1 , y-i-1 ,"step" + i+".properties"));
            step0.addAll(getStep10000(x-i-1 , y-i-1 ,"step" + i+".properties"));
        }



        return step0;
    }

    private static ArrayList<String> getStep0(int x, int y,String step) throws IOException {
        Properties props = new Properties();
        try (var reader = new InputStreamReader(
                new FileInputStream(step),
                StandardCharsets.UTF_8)) {
            props.load(reader);
        }

        ArrayList<String> step0 = new ArrayList<>();

        for (var i = Math.max(1,x); i <= y; i++) {
            String p=props.getProperty(SequenceIndex.valueAt(i) + "");
            if(p!=null) {
                System.out.println("null path for step="+step);
            }else {
                throw new FileNotFoundException("there is no md file for method getStep0 in step :"+step+ "  index="+(SequenceIndex.valueAt(i)));
            }
            step0.add(p);
        }

        return step0;
    }
    private static ArrayList<String> getStep10000(int x, int y,String step) throws IOException {
        Properties props = new Properties();
        try (var reader = new InputStreamReader(
                new FileInputStream(step),
                StandardCharsets.UTF_8)) {
            props.load(reader);
        }

        ArrayList<String> step0 = new ArrayList<>();

        for (var i =Math.max(x,1) ; i <= y; i++) {
            String p=props.getProperty(SequenceIndex.valueAt(i)+10000 + "");
            if(p!=null) {
                System.out.println("null path for step="+step);
            }else {
                throw new FileNotFoundException("there is no md file for method getStep10000 in step :"+step+"  index="+(SequenceIndex.valueAt(i)+10000));
            }
            step0.add(p);
        }

        return step0;
    }

    private static ArrayList<String> getStep10(int x, int y,String step) throws IOException {
        Properties props = new Properties();
        try (var reader = new InputStreamReader(
                new FileInputStream(step),
                StandardCharsets.UTF_8)) {
            props.load(reader);
        }

        ArrayList<String> step0 = new ArrayList<>();
        for (var i = x; i <= y; i++) {
          String p=  props.getProperty(SequenceIndex.valueAt(i)+10 + "");
          if(p!=null) {
              System.out.println("null path for step="+step);
          }else {
              throw new FileNotFoundException("there is no md file for method getStep10 in step :"+step+"  index="+(SequenceIndex.valueAt(i)+10));
          }
            step0.add(p);
        }

        return step0;
    }

    private static void generateHtml(String htmlName, ArrayList<String> step0) throws IOException {
        String outputFileName = htmlName + ".md";

        Set<Path> inputPath = step0.stream().peek(System.out::println).map(Paths::get).peek(System.out::println).collect(Collectors.toSet());
        Path outputPath = Paths.get(outputFileName);

        mergeMarkdownFiles(inputPath, outputPath);

        MarkdownToHtmlConverter.convert(outputPath,
                Path.of(System.getProperty("user.dir") + File.separator + htmlName + ".html"));
    }

    /**
     * متد اصلی برای جستجو و ادغام فایل‌ها (با جاسازی تصاویر به‌صورت Base64)
     */
    public static void mergeMarkdownFiles(Set<Path> sourceDirs, Path outputFile) throws IOException {
        List<Path> mdFiles = new ArrayList<>();
        Path outAbs = outputFile.toAbsolutePath().normalize();

        for (Path sourceDir : sourceDirs) {
            try (Stream<Path> walk = Files.walk(sourceDir)) {
                mdFiles.addAll(walk
                                .peek(System.out::println)
                        .filter(Files::isRegularFile)
                        .filter(path -> path.toString().toLowerCase().endsWith(".md"))
                        // فایل خروجی را از لیست حذف کن
                        .filter(path -> !path.toAbsolutePath().normalize().equals(outAbs))
                        .sorted()
                        .collect(Collectors.toList()));
            }
        }

        // ←← بررسی خارج از حلقه (باگ قبلی رفع شد)
        if (mdFiles.isEmpty()) {
            System.out.println("هیچ فایل .md پیدا نشد.");
            return;
        }
        System.out.println("تعداد فایل‌های یافت شده: " + mdFiles.size());

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            for (Path file : mdFiles) {
                appendFileContent(file, writer);
            }
        }

        System.out.println("عملیات با موفقیت انجام شد!");
        System.out.println("فایل نهایی در اینجا ذخیره شد: " + outputFile.toAbsolutePath());
    }

    /**
     * خواندن محتوای فایل، جایگزینی تصاویر با Base64، نوشتن در فایل خروجی
     */
    private static void appendFileContent(Path file, BufferedWriter writer) throws IOException {
        writer.write("\n\n<!-- SOURCE: " + file.getFileName() + " -->\n");
        writer.write("# File: " + file.getFileName() + "\n\n");
        writer.write("# Location: " + file.getParent().toString() + "\n\n");

        String content = Files.readString(file, StandardCharsets.UTF_8);
        Path baseDir = file.getParent();  // تصاویر نسبت به همین پوشه resolve می‌شوند

        content = replaceHtmlImages(content, baseDir);
        content = replaceMarkdownImages(content, baseDir);

        writer.write(content);
        writer.newLine();
    }

    /** جایگزینی <img src="..."> با data URI */
    private static String replaceHtmlImages(String content, Path baseDir) {
        Matcher m = HTML_IMG.matcher(content);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String dataUri = toDataUri(m.group(3), baseDir);
            String replacement = m.group(1) + m.group(2) + dataUri + m.group(2);
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /** جایگزینی ![alt](url) با data URI */
    private static String replaceMarkdownImages(String content, Path baseDir) {
        Matcher m = MD_IMG.matcher(content);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String dataUri = toDataUri(m.group(2), baseDir);
            m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + dataUri + m.group(3)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /**
     * اگر مسیر تصویر محلی باشد، فایل را می‌خوانیم و به data URI تبدیل می‌کنیم.
     * لینک‌های http/https و data URI دست‌نخورده می‌مانند.
     */
    private static String toDataUri(String src, Path baseDir) {
        if (src.startsWith("data:")
                || src.matches("(?i)^(https?|ftp)://.*")
                || src.startsWith("//")) {
            return src;
        }

        // آدرس ممکن است URL-encode شده باشد (مثل %20)
        String decoded = src;
        try {
            decoded = URLDecoder.decode(src, StandardCharsets.UTF_8);
        } catch (Exception ignored) { }

        Path imgPath = baseDir.resolve(decoded).normalize();
        if (!Files.isRegularFile(imgPath)) {
            System.err.println("⚠ تصویر پیدا نشد: " + imgPath);
            return src; // همان مسیر اصلی
        }

        try {
            byte[] bytes = Files.readAllBytes(imgPath);
            String mime = Files.probeContentType(imgPath);
            if (mime == null) mime = guessMime(imgPath);
            return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            System.err.println("⚠ خطا در خواندن تصویر: " + imgPath + " - " + e.getMessage());
            return src;
        }
    }

    private static String guessMime(Path p) {
        String name = p.getFileName().toString().toLowerCase();
        if (name.endsWith(".png"))  return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".gif"))  return "image/gif";
        if (name.endsWith(".svg"))  return "image/svg+xml";
        if (name.endsWith(".webp")) return "image/webp";
        if (name.endsWith(".bmp"))  return "image/bmp";
        if (name.endsWith(".ico"))  return "image/x-icon";
        return "application/octet-stream";
    }
}