<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

`@ConfigurationProperties` یکی از پرکاربردترین و قدرتمندترین انوتیشن‌های Spring Boot برای **بایند کردن (Binding) تنظیمات خارجی به یک شیء تایپ‌سیف (Type-Safe)** است. این انوتیشن به شما اجازه می‌دهد به‌جای خواندن پراکنده و دستی مقادیر با `@Value`، تمام تنظیمات مرتبط با یک بخش (مثلاً `mail`، `app`، `server`) را در یک کلاس جاوا جمع کنید و به‌صورت خودکار پر نمایید.

در ادامه، تمام جنبه‌های مهم این انوتیشن را با مثال بررسی می‌کنیم.

---

### 1. چرا `@ConfigurationProperties` و نه `@Value`؟
استفاده از `@Value` برای چند مقدار معدود و تک‌مصرف مناسب است، اما برای گروه‌های بزرگ تنظیمات، `@ConfigurationProperties` مزایای کلیدی زیر را دارد:

*   **تایپ‌سیف بودن (Type-Safe):** تبدیل خودکار به `int`، `boolean`، `Duration`، `DataSize`، `Enum` و... را انجام می‌دهد.
*   **پشتیبانی از ساختارهای پیچیده:** به‌راحتی می‌توانید `List`، `Map` و کلاس‌های تودرتو (Nested) را بایند کنید.
*   **اعتبارسنجی (Validation):** با ترکیب با `@Validated` می‌توانید قواعد JSR-380 را اعمال کنید و از بالا آمدن اپلیکیشن با تنظیمات نادرست جلوگیری کنید.
*   **نگهداری آسان‌تر:** همه تنظیمات مرتبط در یک کلاس متمرکز می‌شوند و کد تمیزتر می‌ماند.

---

### 2. نحوه فعال‌سازی
برای اینکه Spring کلاسِ دارای `@ConfigurationProperties` را شناسایی و به‌عنوان Bean ثبت کند، سه راه اصلی وجود دارد:

**روش اول: استفاده از `@Configuration` یا `@Component` روی خود کلاس**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@Configuration
@ConfigurationProperties(prefix = "mail")
public class MailProperties {
    private String host;
    private int port;
    // getters and setters
}
```

</div>

این ساده‌ترین روش است.

**روش دوم: استفاده از `@EnableConfigurationProperties` در کلاس اصلی**
اگر نمی‌خواهید کلاس تنظیمات را با `@Configuration` آلوده کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@SpringBootApplication
@EnableConfigurationProperties(MailProperties.class)
public class MyApp { ... }
```

</div>

در این حالت، `MailProperties` می‌تواند یک POJO ساده باشد.

**روش سوم: استفاده از `@ConfigurationPropertiesScan` (از Spring Boot 2.2 به بعد)**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@SpringBootApplication
@ConfigurationPropertiesScan("com.example.config")
public class MyApp { ... }
```

</div>

این روش کلاس‌های دارای `@ConfigurationProperties` را در پکیج مشخص‌شده اسکن می‌کند و نیازی به `@Component` یا `@EnableConfigurationProperties` نیست.

---

### 3. مثال ساده: تنظیمات مسطح (Flat)
فرض کنید می‌خواهید تنظیمات مربوط به ایمیل را مدیریت کنید.

**کلاس تنظیمات:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@ConfigurationProperties(prefix = "mail")
public class MailProperties {
    private String hostName;
    private int port;
    private String from;

    // getters and setters
}
```

</div>


**فایل `application.properties`:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```properties
mail.hostname=host@mail.com
mail.port=9000
mail.from=mailer@mail.com
```

</div>

Spring به‌صورت خودکار مقادیر را به فیلدهای کلاس بایند می‌کند.

> **نکته:** Spring از **بایندینگ شل (Relaxed Binding)** پشتیبانی می‌کند. یعنی تمام حالت‌های زیر به یک فیلد `hostName` بایند می‌شوند:
> `mail.hostName`، `mail.hostname`، `mail.host_name`، `mail.host-name`، `mail.HOST_NAME`.

---

### 4. ساختارهای تودرتو (Nested): List، Map و Class
`@ConfigurationProperties` به‌راحتی می‌تواند ساختارهای پیچیده را بایند کند.

**کلاس تنظیمات:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@ConfigurationProperties(prefix = "mail")
public class MailProperties {
    private String hostname;
    private List<String> defaultRecipients;
    private Map<String, String> additionalHeaders;
    private Credentials credentials; // کلاس تودرتو

    // getters and setters

    public static class Credentials {
        private String username;
        private String password;
        // getters and setters
    }
}
```

</div>


**فایل `application.properties`:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```properties
mail.hostname=mailer@mail.com
# List
mail.defaultRecipients[0]=admin@mail.com
mail.defaultRecipients[1]=owner@mail.com
# Map
mail.additionalHeaders.redelivery=true
mail.additionalHeaders.secure=true
# Nested Class
mail.credentials.username=john
mail.credentials.password=secret
```

</div>

این ساختار در YAML بسیار خواناتر است:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
mail:
  hostname: mailer@mail.com
  default-recipients:
    - admin@mail.com
    - owner@mail.com
  additional-headers:
    redelivery: true
    secure: true
  credentials:
    username: john
    password: secret
```

</div>



---

### 5. اعتبارسنجی (Validation)
برای فعال‌سازی اعتبارسنجی، باید وابستگی `spring-boot-starter-validation` را به پروژه اضافه کرده و کلاس تنظیمات را با `@Validated` علامت‌گذاری کنید. سپس می‌توانید از انوتیشن‌های استاندارد JSR-380 (مانند `@NotBlank`، `@Min`، `@Max`، `@Pattern` و...) استفاده کنید.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@ConfigurationProperties(prefix = "mail")
@Validated
public class MailProperties {

    @NotBlank
    private String hostName;

    @Min(1025)
    @Max(65536)
    private int port;

    @Pattern(regexp = "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,6}$")
    private String from;

    // getters and setters
}
```

</div>

اگر یکی از این قواعد نقض شود (مثلاً `port` خارج از بازه باشد)، **اپلیکیشن در زمان استارت‌آپ با خطا متوقف می‌شود** و همین موضوع از بروز مشکلات پیکربندی در محیط عملیاتی جلوگیری می‌کند.

---

### 6. بایندینگ سازنده‌ای (Constructor Binding) و کلاس‌های تغییرناپذیر (Immutable)
از Spring Boot 2.2 به بعد، می‌توانید به‌جای استفاده از setterها، از **بایندینگ از طریق سازنده** استفاده کنید. این کار اجازه می‌دهد کلاس تنظیمات **تغییرناپذیر (Immutable)** باشد (فیلدها `final` باشند و setter نداشته باشند).

**با استفاده از `@ConstructorBinding` (Spring Boot 2.2 تا 2.x):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@ConfigurationProperties(prefix = "mail")
@ConstructorBinding
public class MailProperties {
    private final String hostName;
    private final int port;

    public MailProperties(String hostName, int port) {
        this.hostName = hostName;
        this.port = port;
    }
    // فقط getters
}
```

</div>


**با استفاده از `record` (Spring Boot 3 به بعد):**
در Spring Boot 3، اگر کلاس یک **رکورد (record)** باشد، بایندینگ از طریق سازنده به‌صورت **پیش‌فرض** انجام می‌شود و نیازی به `@ConstructorBinding` نیست. همچنین می‌توانید از `@DefaultValue` برای مقادیر پیش‌فرض استفاده کنید.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@ConfigurationProperties(prefix = "app.mail")
@Validated
public record MailProperties(
        @NotBlank String from,
        @DefaultValue("3") @Positive int retries,
        @DefaultValue("5s") Duration timeout
) {}
```

</div>

در این حالت، اگر فقط `app.mail.from` تنظیم شده باشد، `retries` به‌طور خودکار `3` و `timeout` برابر `5s` خواهد بود.

---

### 7. تبدیل نوع (Type Conversion) و انواع پشتیبانی‌شده
`@ConfigurationProperties` از تبدیل خودکار برای انواع مختلف پشتیبانی می‌کند:

*   **Duration:** واحدهای `ns`، `us`، `ms`، `s`، `m`، `h`، `d` به‌طور خودکار شناسایی می‌شوند. اگر واحدی ذکر نشود، پیش‌فرض میلی‌ثانیه است. با `@DurationUnit` می‌توانید واحد پیش‌فرض را تغییر دهید.
    ```properties
    conversion.timeInDefaultUnit=10   # 10 milliseconds
    conversion.timeInNano=9ns          # 9 nanoseconds
    ```
*   **DataSize:** واحدهای `B`، `KB`، `MB`، `GB`، `TB` پشتیبانی می‌شوند. با `@DataSizeUnit` می‌توانید واحد پیش‌فرض را تعیین کنید.
    ```properties
    conversion.sizeInGB=2GB
    conversion.sizeInTB=4
    ```
*   **Enumها:** به‌طور خودکار به مقادیر معتبر Enum نگاشت می‌شوند.

**تبدیل‌کننده سفارشی (Custom Converter):**
اگر نیاز به تبدیل یک فرمت خاص به یک شیء جاوا دارید (مثلاً `"john,2000"` به شیء `Employee`)، می‌توانید یک `Converter<String, Employee>` پیاده‌سازی کرده و آن را با `@ConfigurationPropertiesBinding` ثبت کنید.

---

### 8. استفاده روی متد `@Bean` (برای کلاس‌های شخص ثالث)
اگر می‌خواهید تنظیمات را به کلاسی بایند کنید که **کد آن را در اختیار ندارید** (مثلاً یک کلاس از کتابخانه جانبی)، می‌توانید `@ConfigurationProperties` را روی یک متد `@Bean` قرار دهید.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@Configuration
public class Config {
    @Bean
    @ConfigurationProperties(prefix = "item")
    public Item item() {
        return new Item();
    }
}
```

</div>

با این کار، هر پراپرتی با پیشوند `item` به فیلدهای شیء `Item` بایند می‌شود.

---

### 9. خلاصه و جمع‌بندی
*   **`@ConfigurationProperties`** بهترین جایگزین برای `@Value` هنگام مدیریت گروهی از تنظیمات است.
*   از **ساختارهای تودرتو** (List، Map، کلاس) پشتیبانی می‌کند.
*   با **`@Validated`** می‌توانید اعتبارسنجی قوی در زمان استارت‌آپ اعمال کنید.
*   با **Constructor Binding** و **Records** می‌توانید تنظیمات را به‌صورت تغییرناپذیر (Immutable) نگه دارید.
*   از **Relaxed Binding** پشتیبانی می‌کند و بدین ترتیب نام‌گذاری‌های مختلف (camelCase، kebab-case، snake_case) همه به یک فیلد نگاشت می‌شوند.
*   اگر از **Spring Boot 3** استفاده می‌کنید، ترجیحاً از **`record`** برای کلاس‌های تنظیمات استفاده کنید تا کد تمیزتر و تغییرناپذیرتر باشد.

اگر سؤال دیگری درباره جزئیات خاصی از این انوتیشن (مثلاً نحوه تست کردن آن یا ادغام با Spring Cloud Config) دارید، بپرسید تا بیشتر توضیح دهم.
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
