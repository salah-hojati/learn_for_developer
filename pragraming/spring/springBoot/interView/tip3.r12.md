<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
@StateLess
public class PaymentService {

    @Transactional
    public void processPayment() {

        savePayment();

        throw new RuntimeException("Failed");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void savePayment() {

        paymentRepository.save(new Payment());
    }
}
```

</div>


آیا savePayment() دارای Transaction مستقل است؟
وقتی RuntimeException اتفاق می‌افتد، اطلاعات Payment در دیتابیس باقی می‌ماند یا Rollback می‌شود؟
خیر، `savePayment()` **تراکنش مستقل ندارد** و اطلاعات `Payment` نیز **Rollback می‌شود**. دلیل آن دقیقاً همان موضوعی است که در سؤال قبلی مطرح کردید: **فراخوانی داخلی (Self-Invocation) پروکسی تراکنش را دور می‌زند**.

### 🔍 چرا `REQUIRES_NEW` بی‌اثر می‌ماند؟
در EJB (و همچنین CDI)، مدیریت تراکنش توسط یک **پروکسی** یا **اینترسپتور** انجام می‌شود که فقط وقتی متد از **بیرون Bean** فراخوانی شود، وارد عمل می‌شود. وقتی `processPayment()` درون همان کلاس، متد `savePayment()` را با `this.savePayment()` صدا می‌زند، این فراخوانی مستقیماً به شیء واقعی می‌رود و از لایه پروکسی عبور نمی‌کند. در نتیجه، کانتینر اصلاً متوجه نمی‌شود که `savePayment()` دارای `@Transactional(propagation = REQUIRES_NEW)` است. بنابراین، این متد به‌جای ایجاد یک تراکنش جدید، **در همان تراکنشِ متد بیرونی** (`processPayment`) اجرا می‌شود.

### 💥 سرنوشت `Payment` هنگام بروز `RuntimeException`
چون `processPayment()` با `@Transactional` (معمولاً از نوع `REQUIRED`) اجرا شده، یک تراکنش فعال دارد. متد `savePayment()` هم به‌اجبار در همان تراکنش اجرا می‌شود (نه در تراکنش جدید). وقتی `processPayment()` در انتها `RuntimeException` پرتاب می‌کند، کانتینر کل تراکنش فعلی را **Rollback** می‌کند. در نتیجه، `INSERT` مربوط به `Payment` نیز که در همان تراکنش انجام شده بود، **باطل (Rollback) می‌شود** و اطلاعاتی در دیتابیس باقی نمی‌ماند.

### 💡 چگونه `Payment` مستقل ذخیره شود؟
برای اینکه `savePayment()` واقعاً در یک تراکنش مستقل (`REQUIRES_NEW`) اجرا شود و فارغ از خطای متد بیرونی commit گردد، باید فراخوانی را مجبور کنید از **پروکسی** عبور کند. دو راه‌حل استاندارد وجود دارد:

1.  **تزریق خود (Self-Injection):** نمونه‌ای از خود Bean را تزریق کنید و متد را از طریق آن صدا بزنید:
2. 

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

 ```java
    @Stateless
    public class PaymentService {
        @EJB
        private PaymentService self; // تزریق پروکسی

        @Transactional
        public void processPayment() {
            self.savePayment(); // اکنون از پروکسی عبور می‌کند
            throw new RuntimeException("Failed");
        }
        // ...
    }
  ```

</div>

    در این حالت، `savePayment()` در تراکنش جدید اجرا شده و پس از پایان آن (حتی با وجود خطای بعدی) **Commit می‌شود**.

2.  **انتقال به Bean دیگر (توصیه‌شده):** منطق `savePayment()` را به یک کلاس سرویس جداگانه منتقل کنید و آن را تزریق نمایید. این کار تمیزترین راه است و از نظر طراحی نیز منطقی‌تر است.

اگر `processPayment()` اصلاً `@Transactional` نداشت، باز هم `savePayment()` به‌خاطر نادیده گرفته شدن انوتیشن، **تراکنش جدیدی شروع نمی‌کرد** و ممکن بود بدون تراکنش (یا با تراکنش ضمنیِ خودکار) اجرا شود؛ اما در سناریوی شما که متد بیرونی تراکنش‌دار است، `Payment` قطعاً Rollback می‌شود.

</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
