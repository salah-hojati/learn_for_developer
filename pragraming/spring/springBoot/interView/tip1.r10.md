<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

۹. سؤال تمرینی مصاحبه
فرض کن این دو Bean را داریم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
@Configuration
public class AppConfig {

    @Bean
    public MyService myService() {
        return new MyService();
    }
}
```

</div>


و در یک Auto-Configuration دیگر:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
@AutoConfiguration
public class MyAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(MyService.class)
    public MyService defaultMyService() {
        return new MyService();
    }
}
```

</div>


سؤال: وقتی برنامه اجرا می‌شود، چند Bean از نوع MyService ساخته خواهد شد؟ چرا؟




## پاسخ کوتاه

در سناریوی استاندارد و با فرض اینکه `AppConfig` یک کلاس `@Configuration` معمولی از جنس **تنظیمات کاربر (User Configuration)** باشد، فقط **یک Bean** از نوع `MyService` ساخته می‌شود.

آن هم Bean ای است که در `AppConfig` با نام `myService` تعریف شده است. Bean مربوط به `MyAutoConfiguration` با نام `defaultMyService` ثبت نمی‌شود.

---

## چرا؟

ترتیب پردازش در Spring Boot این‌گونه است:

1. ابتدا **تعریف Beanهای کاربر** مانند `AppConfig.myService` پردازش و در `BeanFactory` ثبت می‌شود.
2. سپس **کلاس‌های Auto-Configuration** پردازش می‌شوند. Spring Boot تضمین می‌کند که Auto-Configurationها بعد از تعریف Beanهای کاربر بارگذاری شوند تا بتوانند در صورت وجود Bean کاربر، عقب‌نشینی کنند.
3. وقتی `MyAutoConfiguration` پردازش می‌شود، شرط `@ConditionalOnMissingBean(MyService.class)` بررسی می‌کند آیا **تا این لحظه** تعریفی از نوع `MyService` در `BeanFactory` ثبت شده است یا نه.
4. چون تعریف `myService` از قبل ثبت شده است، شرط برقرار نمی‌شود و متد `defaultMyService()` اصلاً ثبت نمی‌شود.

بنابراین `defaultMyService` نه‌فقط ساخته نمی‌شود، بلکه **تعریف Bean آن هم ثبت نمی‌شود**. در نتیجه تنها یک Bean از نوع `MyService` در ApplicationContext وجود دارد.

---

## نکتهٔ مهم

اگر هر دو کلاس از جنس Auto-Configuration بودند یا ترتیب پردازش به‌دلیل `@Import` یا تنظیمات صریح `@AutoConfigureBefore/After` تغییر می‌کرد، ممکن بود نتیجه متفاوت شود. در آن حالت ممکن بود هر دو Bean ثبت شوند و در تزریق بر اساس نوع، خطای `NoUniqueBeanDefinitionException` رخ دهد. اما در حالت عادی که `AppConfig` یک Configuration کاربر است و `MyAutoConfiguration` یک Auto-Configuration واقعی است، پاسخ همان **یک Bean** است.
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
