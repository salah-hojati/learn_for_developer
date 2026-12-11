<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


## **سؤال تمرینی مصاحبه**

فرض کن در Production این تنظیم را داریم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
management:
  endpoints:
    web:
      exposure:
        include: "*"

```

</div>


**سه ریسک امنیتی این تنظیم چیست و برای اصلاح آن چه پیشنهادی می‌دهی؟**



نکته کلیدی: `exposure.include: "*"` به معنی عمومی‌شدن خودکار تمام Endpointها بدون هیچ محدودیت دیگری نیست، اما تمام Endpointهای قابل‌دسترسی از طریق Web را در معرض انتشار قرار می‌دهد و باید حتماً با کنترل دسترسی مناسب همراه باشد.
این سؤال از مباحث **Spring Boot Actuator و Security در محیط Production** است. نکته مهم این است که `*` به‌تنهایی به معنی دور زدن Spring Security نیست؛ بلکه تمام Endpointهایی را که قابلیت انتشار Web دارند، برای دسترسی HTTP قابل‌انتشار می‌کند. در نتیجه، اگر کنترل دسترسی مناسبی نداشته باشیم، سطح حمله (Attack Surface) افزایش پیدا می‌کند.

## **۱. سه ریسک امنیتی مهم**

### **ریسک اول: افشای اطلاعات حساس (Information Disclosure)**

با انتشار همه Endpointها، مهاجم ممکن است بتواند به اطلاعات داخلی برنامه دسترسی پیدا کند.

مثلاً:

| Endpoint                | اطلاعاتی که ممکن است افشا شود         |
| ----------------------- | ------------------------------------- |
| `/actuator/env`         | متغیرهای محیطی و Configuration        |
| `/actuator/configprops` | تنظیمات Beanها و Properties           |
| `/actuator/beans`       | ساختار Beanهای داخلی برنامه           |
| `/actuator/mappings`    | مسیر APIها و Mappingها                |
| `/actuator/heapdump`    | اطلاعات حافظه JVM                     |
| `/actuator/threaddump`  | اطلاعات Threadها و وضعیت اجرای برنامه |

خطر اصلی: افشای اطلاعاتی که به مهاجم برای شناسایی ساختار برنامه، سرویس‌ها، تنظیمات و مسیرهای داخلی کمک می‌کنند؛ در برخی موارد حتی اطلاعات حساس یا داده‌های کاربران نیز ممکن است در خروجی‌ها وجود داشته باشند.

### **ریسک دوم: تغییر وضعیت سیستم یا اجرای عملیات مدیریتی (Unauthorized Operations)**

تمام Endpointها صرفاً Read-only نیستند.

برخی از Endpointها می‌توانند عملیات مدیریتی انجام دهند؛ مثلاً:

- `POST /actuator/loggers/...` → تغییر سطح Logging
- `POST /actuator/shutdown` → خاموش‌کردن برنامه، در صورت فعال بودن
- `POST /actuator/sessions/...` → حذف Sessionها، در صورت پشتیبانی و فعال بودن
- سایر Endpointهای مدیریتی یا Custom Actuator Endpointها

اگر این Endpointها بدون Authorization مناسب در دسترس باشند، مهاجم ممکن است بتواند وضعیت برنامه را تغییر دهد، سرویس را مختل کند یا در عملکرد آن اختلال ایجاد کند.

### **ریسک سوم: افزایش سطح حمله و سوءاستفاده برای اختلال در سرویس (Attack Surface / DoS)**

انتشار تمام Endpointها باعث می‌شود مهاجم ابزارها و قابلیت‌های بیشتری برای بررسی و فشار روی برنامه داشته باشد.

برای مثال:

- `heapdump` → دریافت Dump حافظه که می‌تواند حجیم باشد و اطلاعات حساس داخل حافظه را افشا کند.
- `threaddump` → استخراج اطلاعات Threadهای برنامه برای تحلیل وضعیت داخلی.
- `metrics` → مشاهده Metrics و شناسایی منابع و نقاط ضعف احتمالی.
- `logfile` → دریافت Logهای برنامه، در صورت فعال بودن.
- Endpointهای سفارشی → ممکن است عملیات سنگین یا پرهزینه انجام دهند.

این دسترسی‌ها می‌توانند به شناسایی نقاط ضعف، مصرف منابع، افشای داده و در بعضی شرایط ایجاد اختلال در سرویس کمک کنند.

## **۲. راهکار اصلاحی (Security Hardening)**

### **راهکار اول: فقط Endpointهای موردنیاز را Expose کنیم**

به جای این:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
management:
  endpoints:
    web:
      exposure:
        include: "*"
```

</div>


از اصل **Least Privilege** استفاده می‌کنیم؛ یعنی فقط Endpointهایی که واقعاً لازم داریم منتشر شوند.

مثلاً:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
```

</div>


اگر `prometheus` فقط برای مانیتورینگ داخلی استفاده می‌شود، نباید آن را بدون محدودیت در اینترنت منتشر کنیم.

### **راهکار دوم: محدودکردن دسترسی با Spring Security**

Endpointهای مدیریتی را پشت Authentication و Authorization قرار می‌دهیم.

مثلاً فقط کاربر دارای Role مدیریتی بتواند به Actuator دسترسی داشته باشد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/actuator/health").permitAll()
            .requestMatchers("/actuator/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        );

    return http.build();
}
```

</div>


در این مثال:

- `health` برای Health Check عمومی در نظر گرفته شده است.
- سایر مسیرهای Actuator فقط برای کاربر دارای Role `ADMIN` قابل دسترسی هستند.
- این تنظیم باید با Authentication واقعی پروژه (مثلاً OAuth2، JWT یا سایر سازوکارهای امنیتی) همراه باشد.

### **راهکار سوم: جداسازی شبکه و محدودکردن دسترسی در Infrastructure**

حتی اگر Spring Security داشته باشیم، بهتر است Endpointهای مدیریتی را در سطح شبکه هم محدود کنیم.

مثلاً استفاده از یک پورت جداگانه برای Management:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
server:
  port: 8080

management:
  server:
    port: 8081
    address: 127.0.0.1
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
```

</div>


نکته: اگر `management.server.address` را روی `127.0.0.1` قرار دهیم، فقط از داخل همان ماشین قابل دسترسی خواهد بود؛ بنابراین برای Prometheus یا مانیتورینگ خارجی باید معماری دسترسی مناسب دیگری در نظر بگیریم.

در Production می‌توانیم از این روش‌ها نیز استفاده کنیم:

- Firewall و محدودکردن IPهای مجاز
- قرار دادن Management API پشت VPN
- استفاده از Internal Network در Kubernetes
- محدودکردن دسترسی با Network Policy
- عدم انتشار Management Port از طریق Public Load Balancer

## **۳. نسخه پیشنهادی برای Production**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
  endpoint:
    health:
      show-details: never
```

</div>


و در Security:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/actuator/health").permitAll()
            .requestMatchers("/actuator/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        );

    return http.build();
}
```

</div>


این تنظیم نمونه است و باید متناسب با نسخه Spring Boot، Security، نیاز مانیتورینگ و ساختار محیط Production تنظیم شود.

## **۴. جواب آماده برای مصاحبه**

اگر مصاحبه‌کننده این سؤال را بپرسد، می‌توانی این‌طور پاسخ بدهی:

> استفاده از `exposure.include: "*"` باعث می‌شود تمام Actuator Endpointهایی که قابلیت انتشار Web دارند، در معرض دسترسی HTTP قرار بگیرند و Attack Surface برنامه افزایش پیدا کند. البته این تنظیم به‌تنهایی به معنی bypass شدن Spring Security یا عمومی‌شدن قطعی تمام Endpointها نیست.
>
> سه ریسک اصلی آن شامل:
>
> 1. **Information Disclosure**: افشای Configuration، اطلاعات Beanها، Mappingها، Metrics یا داده‌های داخلی برنامه.
> 2. **Unauthorized Operations**: دسترسی غیرمجاز به Endpointهای مدیریتی که می‌توانند تنظیمات را تغییر دهند یا عملیات مخرب انجام دهند.
> 3. **Attack Surface و DoS**: افزایش امکان شناسایی ساختار برنامه، دریافت اطلاعات حجیم مثل Heap Dump و سوءاستفاده از Endpointهای پرهزینه برای اختلال در سرویس.
>
> برای اصلاح، ابتدا فقط Endpointهای موردنیاز مثل `health`، `info` و در صورت نیاز `prometheus` را Expose می‌کنم؛ سپس برای Endpointهای مدیریتی Authentication و Authorization مناسب با Spring Security در نظر می‌گیرم و در سطح Infrastructure نیز دسترسی را با Firewall، شبکه داخلی، VPN یا Network Policy محدود می‌کنم.

نکته طلایی مصاحبه:

**Expose کردن یک Endpoint با Authorize کردن آن دو مفهوم متفاوت هستند.**

- `exposure` مشخص می‌کند Endpoint از چه طریق در دسترس قرار بگیرد.
- `authentication` مشخص می‌کند کاربر چه کسی است.
- `authorization` مشخص می‌کند کاربر اجازه چه کاری را دارد.

پس حتی اگر Endpoint را Expose کرده باشیم، نباید بدون بررسی Authorization آن را در دسترس قرار دهیم.

مستندات رسمی: [Spring Boot Actuator — Endpoints & Security](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html?utm_source=chatgpt.com)
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
