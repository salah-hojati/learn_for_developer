<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# آزمون جامع Java 8 Core — بررسی عمیق و آمادگی مصاحبه

**سطح:** متوسط تا پیشرفته  
**موضوعات:** هر ۱۷ مرحله از جزوه Java 8 Core — Deep Dive  
**روش استفاده:** ابتدا صورت سؤال را پاسخ دهید؛ سپس روی «نمایش پاسخ» کلیک کنید.

> **نکته درباره نمایش پاسخ‌ها:** پاسخ هر سؤال داخل تگ استاندارد HTML یعنی `<details>` قرار گرفته است. این ساختار در GitHub و بسیاری از Markdown Previewها به‌صورت بخش بازشونده کار می‌کند. عنصر `<summary>` نقش عنوان/دکمه باز و بسته کردن پاسخ را دارد. دکمه HTML با `onclick` معمولاً در Markdown غیرفعال یا توسط نمایشگر حذف می‌شود؛ بنابراین `<details>` سازگارترین راه‌حل قابل‌حمل است.
>
> **نکته فنی:** چند ادعای نادقیق در متن مبنا در این آزمون اصلاح شده‌اند؛ از جمله تفاوت `yyyy` و `YYYY`، رفتار `Collectors.toList()`، رفتار `Map.merge()` با مقدار ورودی null، و این واقعیت که `CompletableFuture.allOf()` عموماً برای تکمیل همه Futureها منتظر می‌ماند.

---

## بخش ۱ — انگیزه‌های طراحی Java 8 و Lambdaها

### سؤال ۱. پیش از Java 8، استفاده گسترده از کلاس‌های Anonymous چه هزینه‌هایی داشت؟ Java 8 چه تغییری در پیاده‌سازی Lambdaها ایجاد کرد؟

<details>
<summary>نمایش پاسخ</summary>

در روش قدیمی، کلاس Anonymous معمولاً به یک فایل کلاس جداگانه تبدیل می‌شد. تعداد زیاد این کلاس‌ها می‌توانست تعداد فایل‌های کلاس، بارگذاری کلاس‌ها و پیچیدگی ساختار برنامه را افزایش دهد.

در Java 8، Lambdaها معمولاً با دستور `invokedynamic` و مکانیزم Bootstrap مبتنی بر `LambdaMetafactory` پیاده‌سازی می‌شوند. بدنه Lambda اغلب به یک متد Synthetic منتقل می‌شود و JVM در زمان اجرا سازوکار لازم برای ساخت نمونه‌ای از Functional Interface را برقرار می‌کند. این روش به معنی تولید یک فایل `.class` مستقل روی دیسک برای هر Lambda نیست.

</details>

### سؤال ۲. هنگام کامپایل یک Lambda مانند مثال زیر چه چیزهایی در Bytecode قابل مشاهده است؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Function<String, String> f = s -> s.trim();
```

</div>


<details>
<summary>نمایش پاسخ</summary>

معمولاً بدنه Lambda به یک متد خصوصی Synthetic با نامی شبیه `lambda$...` منتقل می‌شود. محل استفاده از Lambda با دستور `invokedynamic` نمایش داده می‌شود. Bootstrap Method معمولاً به `LambdaMetafactory.metafactory` اشاره می‌کند.

نام دقیق متد Synthetic و جزئیات تولید Bytecode، جزئیات پیاده‌سازی کامپایلر هستند و نباید به‌عنوان قرارداد ثابت زبان Java به آن‌ها وابسته شد.

</details>

### سؤال ۳. نقش `invokedynamic` و `LambdaMetafactory` چیست؟ تفاوت Bootstrap با فراخوانی‌های بعدی چیست؟

<details>
<summary>نمایش پاسخ</summary>

`invokedynamic` امکان پیوند دادن محل فراخوانی را در زمان اجرا فراهم می‌کند. در اولین پیوند موفق یک Call Site، متد Bootstrap اجرا می‌شود. `LambdaMetafactory` اطلاعات مربوط به Functional Interface، متد پیاده‌سازی و نوع امضای موردنیاز را دریافت می‌کند و Call Site مناسب را ایجاد می‌کند.

پس از پیوند، فراخوانی‌های بعدی از Call Site پیوندخورده استفاده می‌کنند و معمولاً Bootstrap دوباره برای همان Call Site اجرا نمی‌شود؛ مگر اینکه سازوکار پیوند مجدداً تغییر کند.

</details>

### سؤال ۴. تفاوت Lambda بدون Capture و Lambda دارای Capture چیست؟ آیا می‌توان تضمین کرد که Lambda بدون Capture همیشه همان Instance را برمی‌گرداند؟

<details>
<summary>نمایش پاسخ</summary>

Lambda بدون Capture به متغیر محلی یا `this` وابسته نیست؛ بنابراین نیازی به نگهداری وضعیت بیرونی ندارد و JVM می‌تواند Instance آن را Cache یا بین فراخوانی‌ها به اشتراک بگذارد.

Lambda دارای Capture باید مقادیر موردنیاز خود، مانند `this` یا متغیرهای محلی effectively final، را نگه دارد. در پیاده‌سازی معمول، برای ارزیابی‌های مختلف ممکن است Instanceهای جداگانه ساخته شوند.

نکته مهم: **مشخصات زبان تضمین نمی‌کند که دو ارزیابی Lambda بدون Capture از نظر هویت (`==`) یکسان باشند یا Lambda دارای Capture حتماً در هر بار ارزیابی Allocation قابل مشاهده‌ای داشته باشد.** بهینه‌سازی JIT نیز ممکن است بعضی Allocationها را حذف کند. بنابراین به هویت Instanceهای Lambda تکیه نکنید.

</details>

### سؤال ۵. چرا نباید فرض کنیم Lambdaها همیشه بدون هزینه‌اند؟ در چه شرایطی Allocation آن‌ها در پروفایل حافظه دیده می‌شود؟

<details>
<summary>نمایش پاسخ</summary>

Lambdaهای دارای Capture ممکن است برای نگهداری وضعیت Captureشده به Instance نیاز داشته باشند. اگر در حلقه پرتکرار مرتب ساخته شوند و JIT نتواند Allocation را حذف کند، تعداد Allocationها در پروفایل حافظه دیده می‌شود.

با این حال، نتیجه‌گیری باید بر اساس اندازه‌گیری باشد؛ چون Escape Analysis و سایر بهینه‌سازی‌های JIT می‌توانند بعضی Allocationها را حذف کنند.

</details>

### سؤال ۶. Stack Trace مربوط به Lambdaها ممکن است چه نام‌هایی نشان دهد؟ چرا؟

<details>
<summary>نمایش پاسخ</summary>

ممکن است نام متدهای Synthetic مانند `lambda$main$0` نمایش داده شود. دلیل آن این است که کامپایلر بدنه Lambda را به متدی با نام تولیدشده منتقل کرده است. برای تحلیل دقیق‌تر می‌توان از Debugger، اطلاعات Line Number و ابزارهای مناسب JVM استفاده کرد؛ اما نباید نام Synthetic Method را API پایدار فرض کرد.

</details>

### سؤال ۷. عبارت زیر چه مفهومی دارد و چه تغییری در نوع Lambda ایجاد می‌کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Runnable r = (Runnable & Serializable) () -> {};
```

</div>


<details>
<summary>نمایش پاسخ</summary>

این عبارت یک **Intersection Type** می‌سازد؛ یعنی شیء باید هم `Runnable` و هم `Serializable` را پیاده‌سازی کند.

برای Lambdaهای Serializable، مسیر Bootstrap می‌تواند از `altMetafactory` استفاده کند و سازوکار Serialization ویژه Lambda، از جمله ساختار مبتنی بر `SerializedLambda` و متد بازیابی تولیدشده توسط کامپایلر، وارد عمل می‌شود.

نباید Lambda را Serializable کنید مگر اینکه واقعاً نیاز به Serialization آن داشته باشید؛ زیرا سازگاری Serialization و نگهداری نسخه‌های کلاس می‌تواند پیچیده باشد.

</details>

---

## بخش ۲ — Functional Interface و SAM

### سؤال ۸. مفهوم SAM چیست؟ آیا وجود چند متد `default` و `static` مانع Functional Interface بودن یک Interface می‌شود؟

<details>
<summary>نمایش پاسخ</summary>

SAM مخفف Single Abstract Method است. Functional Interface باید یک قرارداد Abstract واحد داشته باشد؛ متدهای `default` و `static` در شمارش SAM دخالت ندارند. بنابراین یک Functional Interface می‌تواند چندین متد `default` و `static` داشته باشد.

متدهای عمومی معادل با متدهای `Object` نیز در تعیین تعداد متدهای Abstract مستقل محسوب نمی‌شوند.

</details>

### سؤال ۹. Annotation زیر چه کاری انجام می‌دهد؟ آیا در Runtime رفتار خاصی ایجاد می‌کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
@FunctionalInterface
interface Processor<T> {
 T process(T value);
}
```

</div>


<details>
<summary>نمایش پاسخ</summary>

`@FunctionalInterface` یک کنترل در زمان کامپایل است. کامپایلر بررسی می‌کند که Interface قرارداد Functional Interface را رعایت کند. این Annotation به‌خودی‌خود رفتار اجرایی جدیدی در Runtime ایجاد نمی‌کند.

</details>

### سؤال ۱۰. Type Erasure در مثال زیر چه اثری دارد؟ Instantiated Method Type چه تفاوتی با Erased Method Type دارد؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
interface F<T> {
 T apply(T value);
}

F<String> f = s -> s.toUpperCase();
```

</div>


<details>
<summary>نمایش پاسخ</summary>

پس از Type Erasure، امضای متد Generic در سطح Bytecode تقریباً به `Object apply(Object)` تبدیل می‌شود.

اما در محل استفاده از `F<String>`، نوع مؤثر متد `(String)String` است. این نوع را Instantiated Method Type می‌نامند. مکانیزم Lambda باید تفاوت نوع Erased و نوع نمونه‌سازی‌شده را مدیریت کند؛ از جمله با Cast یا تبدیل‌های لازم.

</details>

### سؤال ۱۱. Boxing و Unboxing در Functional Interfaceها چه هزینه‌ای ممکن است ایجاد کنند؟ مثال مناسب برای جلوگیری از آن بنویسید.

<details>
<summary>نمایش پاسخ</summary>

استفاده از `Function<Integer, Integer>` برای محاسبات عددی ممکن است باعث تبدیل مکرر بین `int` و `Integer` شود. این تبدیل‌ها می‌توانند Allocation و سربار پردازشی ایجاد کنند.

برای عملیات عددی از Functional Interfaceهای Primitive مانند `IntUnaryOperator`، `IntFunction`، `ToIntFunction` و Streamهای Primitive مانند `IntStream` استفاده کنید.

مثال:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
IntUnaryOperator doubleValue = x -> x * 2;
```

</div>


</details>

### سؤال ۱۲. تفاوت `andThen` و `compose` در `Function` چیست؟

<details>
<summary>نمایش پاسخ</summary>

فرض کنید `f` و `g` دو Function باشند:

- `f.andThen(g)` ابتدا `f` و سپس `g` را اجرا می‌کند؛ یعنی `g(f(x))`.
- `f.compose(g)` ابتدا `g` و سپس `f` را اجرا می‌کند؛ یعنی `f(g(x))`.

مثال:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Function<Integer, Integer> plusOne = x -> x + 1;
Function<Integer, Integer> twice = x -> x * 2;

plusOne.andThen(twice).apply(3); // 8
twice.compose(plusOne).apply(3); // 8
```

</div>


</details>

### سؤال ۱۳. آیا `Predicate.and()` و `Predicate.or()` از Short-Circuit پشتیبانی می‌کنند؟ چرا این موضوع مهم است؟

<details>
<summary>نمایش پاسخ</summary>

بله. در `p.and(q)` اگر `p` مقدار `false` بدهد، `q` اجرا نمی‌شود. در `p.or(q)` اگر `p` مقدار `true` بدهد، `q` اجرا نمی‌شود.

این رفتار برای جلوگیری از اجرای محاسبات پرهزینه و نیز جلوگیری از اجرای Side Effectهای غیرضروری اهمیت دارد. در نتیجه ترتیب Predicateها می‌تواند بر عملکرد و رفتار قابل مشاهده اثر بگذارد.

</details>

---

## بخش ۳ — Method Referenceها

### سؤال ۱۴. چهار نوع رایج Method Reference را همراه با مثال توضیح دهید.

<details>
<summary>نمایش پاسخ</summary>

چهار شکل رایج عبارت‌اند از:

1. متد Static: `Integer::parseInt`
2. متد Instance روی یک Object مشخص (Bound): `System.out::println`
3. متد Instance روی آرگومان اول (Unbound): `String::toUpperCase`
4. Constructor Reference: `ArrayList::new`

کامپایلر بر اساس نوع مقصد و Signature متد، سازگاری Reference را بررسی می‌کند.

</details>

### سؤال ۱۵. تفاوت Bound و Unbound Method Reference را با کد نشان دهید.

<details>
<summary>نمایش پاسخ</summary>

در حالت Bound، گیرنده از قبل مشخص است:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Supplier<String> supplier = "hello"::toUpperCase;
```

</div>


در حالت Unbound، گیرنده از آرگومان ورودی گرفته می‌شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Function<String, String> function = String::toUpperCase;
```

</div>


در مثال اول `supplier.get()` همیشه روی همان String مشخص‌شده اجرا می‌شود. در مثال دوم، String ورودی به Function نقش Receiver را دارد.

</details>

### سؤال ۱۶. آیا عبارت زیر معتبر است؟ دلیل خود را توضیح دهید.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
BiFunction<String, Integer, String> f = String::substring;
```

</div>


<details>
<summary>نمایش پاسخ</summary>

بله، این انتساب معتبر است. آرگومان اول `BiFunction` به‌عنوان Receiver متد `substring` و آرگومان دوم به‌عنوان اندیس شروع استفاده می‌شود؛ بنابراین با `substring(int)` سازگار است.

وجود Overload به‌تنهایی به معنی ابهام نیست. کامپایلر از تعداد و نوع پارامترهای Functional Interface مقصد برای انتخاب Overload سازگار استفاده می‌کند. ابهام زمانی رخ می‌دهد که بیش از یک انتخاب با Target Type سازگار باشد.

</details>

### سؤال ۱۷. این عبارت چه نوع تابعی را می‌سازد؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
IntFunction<String[]> arrayFactory = String[]::new;
```

</div>


<details>
<summary>نمایش پاسخ</summary>

یک تابع می‌سازد که یک عدد صحیح دریافت می‌کند و آرایه‌ای از String با همان طول برمی‌گرداند.

مثال:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String[] values = arrayFactory.apply(5);
```

</div>


آرایه‌ای با پنج خانه ساخته می‌شود. جزئیات دقیق پیاده‌سازی Bytecode این Reference وابسته به کامپایلر است؛ نکته اصلی رفتار تابعی آن است.

</details>

### سؤال ۱۸. چه زمانی Lambda را به Method Reference ترجیح می‌دهید؟

<details>
<summary>نمایش پاسخ</summary>

وقتی فقط یک متد را بدون منطق اضافه فراخوانی می‌کنیم، Method Reference معمولاً خواناتر است. اما اگر نیاز به تغییر ترتیب آرگومان‌ها، افزودن شرط، تبدیل داده، تعیین صریح نوع برای رفع ابهام یا نام‌گذاری Receiver داشته باشیم، Lambda مناسب‌تر است.

</details>

---

## بخش ۴ — Default و Static Method در Interface

### سؤال ۱۹. تفاوت Default Method و Static Method در Interface چیست؟

<details>
<summary>نمایش پاسخ</summary>

Default Method یک متد Instance است و کلاس پیاده‌سازی‌کننده می‌تواند آن را به ارث ببرد یا Override کند. Static Method متعلق به خود Interface است و از طریق نام Interface فراخوانی می‌شود؛ کلاس پیاده‌سازی‌کننده آن را به ارث نمی‌برد.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
MyInterface.defaultMethod(); // برای static نیست؛ این فراخوانی معتبر نیست.
MyInterface.staticMethod();  // فراخوانی متد static
```

</div>


برای Default Method باید یک Instance داشته باشیم.

</details>

### سؤال ۲۰. سه قانون اصلی حل تعارض Default Methodها را توضیح دهید.

<details>
<summary>نمایش پاسخ</summary>

1. متد موجود در کلاس بر Default Methodهای Interface اولویت دارد.
2. اگر یک Interface از Interface دیگر ارث‌بری کرده باشد و هر دو متد هم‌امضا داشته باشند، پیاده‌سازی Interface مشخص‌تر اولویت دارد.
3. اگر دو Interface نامرتبط Default Method متعارض داشته باشند، کلاس باید متد را Override کند و در صورت نیاز با `A.super.method()` یا `B.super.method()` پیاده‌سازی موردنظر را صریحاً فراخوانی کند.

</details>

### سؤال ۲۱. کد زیر چرا نیازمند Override در کلاس `C` است؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
interface A {
 default String name() { return "A"; }
}

interface B {
 default String name() { return "B"; }
}

class C implements A, B { }
```

</div>


<details>
<summary>نمایش پاسخ</summary>

هر دو Interface یک Default Method با Signature یکسان ارائه کرده‌اند و هیچ‌کدام مشخص‌تر از دیگری نیست. بنابراین کامپایلر نمی‌تواند یکی را خودکار انتخاب کند. کلاس `C` باید `name()` را Override کند.

</details>

### سؤال ۲۲. چرا Interface نمی‌تواند یک Default Method برای `equals(Object)`، `hashCode()` یا `toString()` تعریف کند؟

<details>
<summary>نمایش پاسخ</summary>

قواعد زبان اجازه نمی‌دهند Interface یک Default Method تعریف کند که با یک متد عمومی غیرخصوصی `Object` هم‌ارز باشد. همه کلاس‌ها این رفتارها را از `Object` دارند و انتخاب آن‌ها از طریق Default Method در Interface مجاز نیست.

</details>

### سؤال ۲۳. اضافه کردن Default Method به یک Interface قدیمی چه تفاوتی با اضافه کردن Abstract Method دارد؟

<details>
<summary>نمایش پاسخ</summary>

اضافه کردن Default Method معمولاً Binary Compatible است؛ زیرا کلاس‌های قدیمی که Interface را پیاده‌سازی کرده‌اند، می‌توانند پیاده‌سازی پیش‌فرض را به ارث ببرند.

اضافه کردن Abstract Method جدید می‌تواند پیاده‌سازی‌های قدیمی را دچار مشکل کند؛ زیرا آن کلاس‌ها متد جدید را پیاده‌سازی نکرده‌اند. البته حتی اضافه کردن Default Method نیز در صورت وجود تعارض‌های خاص میان Interfaceها یا متدهای موجود می‌تواند نیازمند بررسی سازگاری باشد.

</details>

---

## بخش ۵ — Stream Internals و Spliterator

### سؤال ۲۴. چرا Intermediate Operationهای Stream معمولاً Lazy هستند؟

<details>
<summary>نمایش پاسخ</summary>

فراخوانی‌هایی مانند `filter` و `map` معمولاً فقط Stageهای Pipeline را می‌سازند و عناصر را همان لحظه پردازش نمی‌کنند. پردازش واقعی معمولاً زمانی شروع می‌شود که Terminal Operation مانند `collect`، `count` یا `forEach` فراخوانی شود.

این طراحی اجازه می‌دهد عملیات‌ها با هم ترکیب شوند و از پیمایش‌های غیرضروری جلوگیری شود.

</details>

### سؤال ۲۵. در مثال زیر، چه زمانی داده‌ها واقعاً پردازش می‌شوند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
List<String> result = names.stream()
 .filter(s -> s.length() > 3)
 .map(String::toUpperCase)
 .collect(Collectors.toList());
```

</div>


<details>
<summary>نمایش پاسخ</summary>

ساخت Stream، `filter` و `map` به‌تنهایی عناصر را پردازش نمی‌کنند. با اجرای `collect` ارزیابی Pipeline شروع می‌شود و عناصر از منبع عبور می‌کنند؛ ابتدا از Filter و سپس از Map و در نهایت وارد Collector می‌شوند.

</details>

### سؤال ۲۶. Sink در پیاده‌سازی داخلی Stream چه نقشی دارد؟ مدل Push را توضیح دهید.

<details>
<summary>نمایش پاسخ</summary>

Sink یک رابط داخلی برای دریافت عناصر و اتصال منطق عملیات‌های مختلف است. هر Stage می‌تواند Sink مرحله پایین‌دست را Wrap کند و هنگام دریافت عنصر، منطق خودش را اجرا کرده و در صورت لزوم عنصر را به Sink بعدی منتقل کند.

در مدل Push، منبع عناصر را به زنجیره Sink می‌فرستد؛ هر Sink عنصر را پردازش می‌کند و آن را به مرحله بعد تحویل می‌دهد.

</details>

### سؤال ۲۷. چرا استفاده مجدد از یک Stream مجاز نیست؟

<details>
<summary>نمایش پاسخ</summary>

Stream برای یک Pipeline و یک بار ارزیابی طراحی شده است. بعد از اجرای Terminal Operation، Stream مصرف‌شده محسوب می‌شود. استفاده مجدد از آن ممکن است `IllegalStateException` ایجاد کند.

اگر به پردازش مجدد نیاز دارید، معمولاً باید از منبع داده دوباره Stream بسازید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Supplier<Stream<String>> supplier = () -> names.stream();
```

</div>


</details>

### سؤال ۲۸. ویژگی‌های `ORDERED`، `DISTINCT`، `SORTED`، `SIZED` و `SUBSIZED` در Spliterator چه معنایی دارند؟

<details>
<summary>نمایش پاسخ</summary>

- `ORDERED`: ترتیب Encounter عناصر معنی‌دار است.
- `DISTINCT`: عناصر تکراری نیستند.
- `SORTED`: عناصر دارای ترتیب مرتب‌سازی مشخص هستند.
- `SIZED`: اندازه دقیق بخش فعلی معلوم است.
- `SUBSIZED`: Spliteratorهای حاصل از Split نیز اندازه دقیق دارند.

این ویژگی‌ها می‌توانند به Stream کمک کنند بعضی عملیات‌ها را ساده‌تر یا بهینه‌تر انجام دهد.

</details>

### سؤال ۲۹. چرا `count()` گاهی بدون پیمایش تمام عناصر اجرا می‌شود؟ چه عملیاتی می‌تواند این بهینه‌سازی را از بین ببرد؟

<details>
<summary>نمایش پاسخ</summary>

اگر منبع ویژگی `SIZED` داشته باشد و عملیات‌های میانی تعداد عناصر را تغییر ندهند، پیاده‌سازی می‌تواند تعداد عناصر را مستقیماً از اندازه منبع به دست آورد.

عملیاتی مانند `filter` تعداد عناصر را تغییر می‌دهد و معمولاً باعث از بین رفتن امکان استفاده از اندازه دقیق می‌شود؛ بنابراین برای محاسبه Count باید عناصر بررسی شوند.

</details>

### سؤال ۳۰. چرا این کد برای منبع بی‌نهایت مشکل‌ساز است؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Stream.iterate(1, n -> n + 1).sorted().limit(5).forEach(System.out::println);
```

</div>


<details>
<summary>نمایش پاسخ</summary>

`sorted()` برای تعیین ترتیب نهایی به مشاهده تمام عناصر ورودی نیاز دارد. منبع بی‌نهایت هرگز تمام نمی‌شود؛ بنابراین Sort نمی‌تواند به خروجی نهایی برسد و ممکن است مصرف حافظه پیوسته افزایش پیدا کند تا برنامه با کمبود حافظه مواجه شود.

قرار دادن `limit` بعد از `sorted` مشکل را حل نمی‌کند؛ چون Sort باید پیش از تحویل خروجی محدودشده، ورودی را مرتب کند.

</details>

### سؤال ۳۱. Short-Circuit در Stream یعنی چه؟ سه Terminal Operation نمونه نام ببرید.

<details>
<summary>نمایش پاسخ</summary>

Short-Circuit یعنی عملیات بتواند پیش از مصرف تمام عناصر منبع به نتیجه برسد. نمونه‌ها:

- `anyMatch`: به محض یافتن یک عنصر مطابق شرط می‌تواند متوقف شود.
- `findFirst` یا `findAny`: پس از یافتن نتیجه مناسب می‌تواند پایان یابد.
- `noneMatch` و `allMatch`: در صورت یافتن مورد نقض‌کننده شرط می‌توانند زودتر متوقف شوند.

`limit` نیز یک Intermediate Operation کوتاه‌کننده است.

</details>

---

## بخش ۶ — Intermediate Operationها: Stateful و Stateless

### سؤال ۳۲. تفاوت Stateful و Stateless Intermediate Operation چیست؟ برای هرکدام دو مثال بزنید.

<details>
<summary>نمایش پاسخ</summary>

Stateless برای پردازش هر عنصر به وضعیت انباشته‌شده از عناصر قبلی نیاز ندارد؛ مانند `map` و `filter`.

Stateful برای تولید نتیجه ممکن است به اطلاعات چند عنصر یا کل جریان نیاز داشته باشد؛ مانند `distinct` و `sorted`. عملیات `skip` و `limit` نیز وضعیت مربوط به تعداد عناصر مصرف‌شده را نگه می‌دارند و در Parallel ممکن است هماهنگی بیشتری لازم داشته باشند.

</details>

### سؤال ۳۳. آیا `flatMap` از نظر دسته‌بندی Stream یک Stateful Operation است؟ چه نکته عملکردی درباره آن باید بدانید؟

<details>
<summary>نمایش پاسخ</summary>

`flatMap` در دسته‌بندی رسمی عملیات میانی، یک Stateless Intermediate Operation محسوب می‌شود. این متد برای هر عنصر یک Stream تولید و عناصر Streamهای داخلی را Flatten می‌کند.

با این حال، Streamهای داخلی و منطق تولید آن‌ها می‌توانند بر عملکرد و Short-Circuiting اثر بگذارند. نباید تصور کرد اجرای تابع Mapper یا تولید Streamهای داخلی بدون هزینه است.

</details>

### سؤال ۳۴. چرا استفاده از `peek` برای تغییر وضعیت اشیای مشترک خطرناک است؟

<details>
<summary>نمایش پاسخ</summary>

در حالت Parallel ترتیب و Thread اجرای `peek` تضمین‌شده نیست. اگر چند Thread یک وضعیت مشترک را تغییر دهند، ممکن است Race Condition، داده از دست‌رفته یا نتیجه غیرقابل‌پیش‌بینی ایجاد شود.

`peek` بیشتر برای مشاهده و Debug جریان مناسب است، نه پیاده‌سازی منطق اصلی یا تغییر State.

</details>

### سؤال ۳۵. چرا `sorted()` یک Pipeline را از نظر حافظه پرهزینه می‌کند؟

<details>
<summary>نمایش پاسخ</summary>

برای مرتب‌سازی عمومی، سیستم باید عناصر را جمع‌آوری و مرتب کند؛ بنابراین معمولاً حافظه‌ای متناسب با تعداد عناصر، یعنی در حد O(n)، مصرف می‌شود. در حالت Parallel نیز هماهنگی و ادغام نتایج می‌تواند سربار بیشتری ایجاد کند.

</details>

### سؤال ۳۶. تفاوت اثر `limit()` در Stream ترتیبی و موازی چیست؟

<details>
<summary>نمایش پاسخ</summary>

در Stream ترتیبی، کافی است تعداد مشخصی عنصر از Encounter Order دریافت شود و سپس پردازش متوقف گردد.

در Stream موازی، اگر ترتیب عناصر مهم باشد، سیستم باید مشخص کند کدام عناصر از نظر ترتیب اصلی جزو N عنصر اول هستند. هماهنگی میان بخش‌های موازی می‌تواند هزینه‌بر باشد. استفاده از `unordered()` در شرایطی که ترتیب لازم نیست، ممکن است برخی بهینه‌سازی‌ها را ممکن کند.

</details>

---

## بخش ۷ — Terminal Operation و Reduce

### سؤال ۳۷. تفاوت `forEach()` و `forEachOrdered()` چیست؟

<details>
<summary>نمایش پاسخ</summary>

`forEach()` ترتیب Encounter را در حالت Parallel تضمین نمی‌کند و عملیات می‌تواند روی چند Thread اجرا شود.

`forEachOrdered()` ترتیب Encounter را حفظ می‌کند. حفظ ترتیب ممکن است نیازمند هماهنگی و تحویل ترتیبی عناصر باشد و بخشی از مزیت اجرای موازی را کاهش دهد.

</details>

### سؤال ۳۸. تفاوت سه شکل `reduce` را توضیح دهید.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Optional<Integer> a = stream.reduce(Integer::sum);
Integer b = stream.reduce(0, Integer::sum);
Integer c = stream.reduce(0, Integer::sum, Integer::sum);
```

</div>


<details>
<summary>نمایش پاسخ</summary>

- شکل اول Identity ندارد و برای Stream خالی `Optional.empty()` برمی‌گرداند.
- شکل دوم Identity دارد و برای Stream خالی همان Identity، در اینجا صفر، را برمی‌گرداند.
- شکل سوم علاوه بر Identity و Accumulator، یک Combiner دارد که برای ادغام نتایج جزئی در اجرای موازی استفاده می‌شود.

</details>

### سؤال ۳۹. چرا تابع Accumulator در Parallel Reduce باید Associative باشد؟

<details>
<summary>نمایش پاسخ</summary>

در پردازش موازی، عناصر به بخش‌های مختلف تقسیم می‌شوند و نتایج جزئی با ترتیب گروه‌بندی متفاوت ادغام می‌شوند. اگر عملگر Associative نباشد، نتیجه به نحوه تقسیم و ادغام وابسته می‌شود.

قانون نمونه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```text
(a op b) op c == a op (b op c)
```

</div>


جمع اعداد صحیح در محدوده بدون Overflow، نمونه مناسبی از عملگر Associative است. تفریق نمونه مناسبی نیست.

</details>

### سؤال ۴۰. Identity در `reduce` باید چه خاصیتی داشته باشد؟

<details>
<summary>نمایش پاسخ</summary>

Identity باید عنصر خنثی Accumulator باشد. برای هر مقدار `x` باید رابطه زیر برقرار باشد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
accumulator.apply(identity, x).equals(x)
```

</div>


همچنین در Reduce سه‌آرگومانی باید قرارداد سازگاری Accumulator و Combiner نیز رعایت شود.

</details>

### سؤال ۴۱. تفاوت `reduce` و `collect` چیست؟ برای ساختن یک List کدام مناسب‌تر است؟

<details>
<summary>نمایش پاسخ</summary>

`reduce` برای ترکیب مقادیر با یک عملگر کاهش مناسب است و بهتر است به‌صورت غیرتغییردهنده استفاده شود.

`collect` برای کاهش Mutable طراحی شده است و می‌تواند یک Container مانند List، Set یا Map را به‌صورت مرحله‌ای پر کند. برای جمع‌آوری عناصر در یک List معمولاً `collect(Collectors.toList())` مناسب‌تر است.

</details>

### سؤال ۴۲. تفاوت `findFirst()` و `findAny()` در Parallel Stream چیست؟

<details>
<summary>نمایش پاسخ</summary>

`findFirst()` در صورت وجود Encounter Order باید اولین عنصر از نظر آن ترتیب را برگرداند؛ این الزام ممکن است هماهنگی بیشتری ایجاد کند.

`findAny()` اجازه می‌دهد هر عنصر مناسبی برگردد؛ در حالت Parallel ممکن است زودتر نتیجه دهد، زیرا لازم نیست حتماً اولین عنصر از ترتیب اصلی را پیدا کند.

</details>

---

## بخش ۸ — Collectorها

### سؤال ۴۳. پنج متد اصلی Interface مربوط به `Collector<T, A, R>` را نام ببرید و نقش هرکدام را توضیح دهید.

<details>
<summary>نمایش پاسخ</summary>

- `supplier`: ساخت Accumulator جدید از نوع `A`.
- `accumulator`: افزودن یک عنصر `T` به Accumulator.
- `combiner`: ادغام دو Accumulator برای پردازش موازی.
- `finisher`: تبدیل Accumulator نهایی به نتیجه `R`.
- `characteristics`: اعلام ویژگی‌هایی مانند `CONCURRENT`، `UNORDERED` و `IDENTITY_FINISH`.

</details>

### سؤال ۴۴. ویژگی‌های `CONCURRENT`، `UNORDERED` و `IDENTITY_FINISH` چه معنایی دارند؟

<details>
<summary>نمایش پاسخ</summary>

- `CONCURRENT`: Accumulator برای فراخوانی هم‌زمان مطابق قرارداد Collector طراحی شده است؛ در شرایط مناسب می‌توان چند Thread را روی یک Accumulator مشترک به‌کار گرفت.
- `UNORDERED`: Collector تعهدی به حفظ ترتیب Encounter ندارد.
- `IDENTITY_FINISH`: نوع Accumulator با نوع نتیجه نهایی سازگار است و Finisher عملاً تبدیل خاصی انجام نمی‌دهد.

این ویژگی‌ها باید دقیقاً مطابق رفتار واقعی Collector اعلام شوند؛ اعلام نادرست آن‌ها می‌تواند به نتیجه اشتباه یا Race Condition منجر شود.

</details>

### سؤال ۴۵. آیا در Java 8، `Collectors.toList()` الزاماً یک Defensive Copy انجام می‌دهد و فاقد `IDENTITY_FINISH` است؟

<details>
<summary>نمایش پاسخ</summary>

خیر. این ادعا درست نیست. در پیاده‌سازی Java 8، `Collectors.toList()` معمولاً از `ArrayList` به‌عنوان Accumulator استفاده می‌کند و دارای `IDENTITY_FINISH` است. قرارداد API نیز نوع دقیق و قابلیت تغییرپذیری List را تضمین نمی‌کند؛ بنابراین نباید به این فرض وابسته شد که همیشه ArrayList مشخصی دریافت می‌کنید یا نتیجه حتماً قابل‌تغییر است.

همچنین `toSet()` و `toMap()` نیز در پیاده‌سازی استاندارد دارای رفتار Identity Finish هستند؛ ادعای اینکه این Collectorها به‌طور عمومی Defensive Copy انجام می‌دهند صحیح نیست.

</details>

### سؤال ۴۶. رفتار `Collectors.toMap()` در صورت وجود Key تکراری چیست؟ چگونه آن را مدیریت می‌کنید؟

<details>
<summary>نمایش پاسخ</summary>

اگر دو عنصر به یک Key یکسان تبدیل شوند و Merge Function ارائه نشده باشد، `toMap` معمولاً `IllegalStateException` پرتاب می‌کند.

برای مدیریت Keyهای تکراری باید Merge Function ارائه کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Map<String, Integer> result = values.stream()
 .collect(Collectors.toMap(
  Value::getCode,
  Value::getAmount,
  Integer::sum
 ));
```

</div>


در این مثال مقادیر مربوط به Key تکراری با هم جمع می‌شوند.

</details>

### سؤال ۴۷. اگر Value تولیدشده برای `Collectors.toMap()` برابر null باشد، چه اتفاقی می‌افتد؟

<details>
<summary>نمایش پاسخ</summary>

در پیاده‌سازی استاندارد Java 8، `toMap` از سازوکاری مبتنی بر `Map.merge()` استفاده می‌کند و مقدار ورودی `merge` نباید null باشد؛ بنابراین Value برابر null باعث `NullPointerException` می‌شود.

راه‌حل معمول، حذف مقادیر null قبل از Collect یا مدیریت ساخت Map به شکل سفارشی است.

</details>

### سؤال ۴۸. چرا `groupingBy()` کلید null را نمی‌پذیرد، حتی اگر HashMap بتواند کلید null داشته باشد؟

<details>
<summary>نمایش پاسخ</summary>

پیاده‌سازی `Collectors.groupingBy()` نتیجه Classifier را با `Objects.requireNonNull` بررسی می‌کند. بنابراین حتی اگر Map مقصد از نظر فنی کلید null را پشتیبانی کند، خود Collector کلید null را رد می‌کند.

</details>

### سؤال ۴۹. اگر بخواهید ترتیب گروه‌ها مطابق اولین مشاهده حفظ شود، چگونه `groupingBy()` را می‌نویسید؟

<details>
<summary>نمایش پاسخ</summary>

از Overload سه‌آرگومانی و Supplier مربوط به `LinkedHashMap` استفاده می‌کنیم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Map<String, List<Person>> grouped = people.stream()
 .collect(Collectors.groupingBy(
  Person::getCity,
  LinkedHashMap::new,
  Collectors.toList()
 ));
```

</div>


این انتخاب ترتیب درج Keyها را در Map حفظ می‌کند. رفتار دقیق ترتیب عناصر داخل هر گروه نیز تابع Collector پایین‌دستی است.

</details>

### سؤال ۵۰. تفاوت `groupingBy()` و `partitioningBy()` چیست؟

<details>
<summary>نمایش پاسخ</summary>

`groupingBy` عناصر را بر اساس یک Classifier به گروه‌های مختلف تقسیم می‌کند.

`partitioningBy` بر اساس Predicate فقط دو گروه منطقی `true` و `false` ایجاد می‌کند و Map حاصل دقیقاً دو کلید بولی دارد؛ حتی اگر یکی از گروه‌ها خالی باشد.

</details>

### سؤال ۵۱. یک مثال از `collectingAndThen()` برای ساخت List غیرقابل‌تغییر بنویسید.

<details>
<summary>نمایش پاسخ</summary>

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
List<String> immutable = values.stream()
 .collect(Collectors.collectingAndThen(
  Collectors.toList(),
  Collections::unmodifiableList
 ));
```

</div>


ابتدا عناصر در List جمع‌آوری می‌شوند و سپس Finisher آن را به نمای غیرقابل‌تغییر تبدیل می‌کند. در Java 8 متد `Collectors.toUnmodifiableList()` وجود ندارد؛ این متد در نسخه‌های بعدی اضافه شد.

</details>

### سؤال ۵۲. در Collector سفارشی، چرا Combiner معمولاً Accumulator سمت چپ را تغییر می‌دهد و همان را برمی‌گرداند؟

<details>
<summary>نمایش پاسخ</summary>

برای جلوگیری از Allocationهای غیرضروری، Combiner می‌تواند عناصر Accumulator سمت راست را به سمت چپ اضافه کند و همان Accumulator سمت چپ را برگرداند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
(left, right) -> {
 left.addAll(right);
 return left;
}
```

</div>


این کار معمولاً کارآمد است؛ اما مهم‌تر از تغییر دادن، رعایت قرارداد Collector، Associativity و جلوگیری از اشتراک ناامن Accumulatorهاست. پیاده‌سازی Combiner الزاماً مجبور نیست همیشه همان شیء سمت چپ را برگرداند، به شرط رعایت قرارداد.

</details>

---

## بخش ۹ — Optional

### سؤال ۵۳. چرا `Optional.of(null)` خطا می‌دهد و چه زمانی باید از `Optional.ofNullable()` استفاده کرد؟

<details>
<summary>نمایش پاسخ</summary>

`Optional.of()` مقدار null را قبول نمی‌کند و در صورت دریافت null، `NullPointerException` می‌دهد. اگر ورودی ممکن است null باشد، از `Optional.ofNullable(value)` استفاده می‌کنیم؛ این متد برای null، `Optional.empty()` برمی‌گرداند.

</details>

### سؤال ۵۴. تفاوت اجرایی `orElse()` و `orElseGet()` چیست؟

<details>
<summary>نمایش پاسخ</summary>

آرگومان `orElse()` پیش از فراخوانی متد ارزیابی می‌شود؛ بنابراین حتی اگر Optional پر باشد، عبارت پیش‌فرض اجرا شده است.

در `orElseGet()`، Supplier فقط زمانی اجرا می‌شود که Optional خالی باشد.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
userOptional.orElse(createExpensiveDefault());
userOptional.orElseGet(() -> createExpensiveDefault());
```

</div>


اگر ساخت مقدار پیش‌فرض پرهزینه یا دارای Side Effect باشد، معمولاً `orElseGet()` مناسب‌تر است.

</details>

### سؤال ۵۵. تفاوت `map()` و `flatMap()` در Optional چیست؟

<details>
<summary>نمایش پاسخ</summary>

`map()` مقدار داخل Optional را به مقدار دیگری تبدیل می‌کند. اگر تابع تبدیل خودش Optional برگرداند، نتیجه ممکن است به شکل `Optional<Optional<T>>` درآید.

`flatMap()` برای تابعی مناسب است که خودش Optional برمی‌گرداند و از تو در تو شدن Optional جلوگیری می‌کند.

</details>

### سؤال ۵۶. چرا استفاده از `==` برای مقایسه Optionalها توصیه نمی‌شود؟

<details>
<summary>نمایش پاسخ</summary>

Optional یک Value-Based Class است. برابری محتوایی باید با `equals()` بررسی شود، نه هویت شیء با `==`. مشخصات Optional تضمین نمی‌کند که دو Optional دارای محتوای یکسان، همان Instance باشند.

همچنین نباید روی Optional قفل هم‌زمانی گرفت یا به هویت آن برای منطق برنامه وابسته شد.

</details>

### سؤال ۵۷. چرا `Optional<List<T>>` معمولاً طراحی مناسبی نیست؟

<details>
<summary>نمایش پاسخ</summary>

اگر نتیجه یک مجموعه است، بهتر است نبودن نتیجه با یک List خالی نمایش داده شود. در غیر این صورت مصرف‌کننده باید هم خالی بودن Optional و هم خالی بودن List را بررسی کند؛ در حالی که در بسیاری از APIها یک Collection خالی قرارداد ساده‌تر و روشن‌تری ارائه می‌دهد.

</details>

### سؤال ۵۸. آیا Java 8 دارای `Optional.stream()` است؟ اگر فهرستی از `Optional<User>` داشته باشید، در Java 8 چگونه مقدارهای موجود را استخراج می‌کنید؟

<details>
<summary>نمایش پاسخ</summary>

خیر. `Optional.stream()` در Java 9 اضافه شد. در Java 8 می‌توان نوشت:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
List<User> present = optionals.stream()
 .filter(Optional::isPresent)
 .map(Optional::get)
 .collect(Collectors.toList());
```

</div>


</details>

---

## بخش ۱۰ — Date and Time API

### سؤال ۵۹. چرا کلاس‌های `java.time` مانند `LocalDate` و `LocalDateTime` Immutable طراحی شده‌اند؟

<details>
<summary>نمایش پاسخ</summary>

Immutable بودن باعث می‌شود نمونه‌ها پس از ساخته شدن تغییر نکنند. متدهایی مانند `plusDays()` و `withMonth()` نمونه جدید برمی‌گردانند. این ویژگی اشتراک‌گذاری اشیا بین Threadها را ایمن‌تر و رفتار API را قابل‌پیش‌بینی‌تر می‌کند.

</details>

### سؤال ۶۰. چرا کد زیر تاریخ را تغییر نمی‌دهد؟ نسخه صحیح را بنویسید.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
LocalDate date = LocalDate.now();
date.plusDays(1);
```

</div>


<details>
<summary>نمایش پاسخ</summary>

چون `LocalDate` Immutable است و `plusDays()` نمونه جدیدی برمی‌گرداند. نتیجه باید ذخیره شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
date = date.plusDays(1);
```

</div>


یا:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
LocalDate tomorrow = date.plusDays(1);
```

</div>


</details>

### سؤال ۶۱. تفاوت `Duration` و `Period` چیست؟ چرا `Duration.ofDays(30)` با `Period.ofMonths(1)` برابر نیست؟

<details>
<summary>نمایش پاسخ</summary>

`Duration` مقدار زمان سپری‌شده را بر مبنای ثانیه و نانوثانیه بیان می‌کند. `Period` فاصله تقویمی را با سال، ماه و روز بیان می‌کند.

۳۰ روز Duration برابر ۷۲۰ ساعت است؛ اما یک ماه تقویمی بسته به ماه و سال ممکن است ۲۸، ۲۹، ۳۰ یا ۳۱ روز باشد.

</details>

### سؤال ۶۲. تفاوت `Instant`، `LocalDateTime`، `OffsetDateTime` و `ZonedDateTime` چیست؟

<details>
<summary>نمایش پاسخ</summary>

- `Instant`: یک نقطه مشخص روی خط زمان، مستقل از منطقه زمانی محلی.
- `LocalDateTime`: تاریخ و ساعت محلی بدون Offset و Zone.
- `OffsetDateTime`: تاریخ و ساعت همراه با Offset نسبت به UTC.
- `ZonedDateTime`: تاریخ و ساعت همراه با ZoneId و قواعد منطقه زمانی؛ از جمله قواعد DST.

برای ذخیره یک لحظه جهانی معمولاً `Instant` مناسب است؛ برای زمان‌بندی‌های مبتنی بر منطقه زمانی کاربر، `ZonedDateTime` یا ترکیب تاریخ/زمان و ZoneId ممکن است مناسب‌تر باشد.

</details>

### سؤال ۶۳. در الگوی DateTime تفاوت `yyyy`، `uuuu` و `YYYY` چیست؟

<details>
<summary>نمایش پاسخ</summary>

- `yyyy`: سال مبتنی بر Era یا Year-of-Era.
- `uuuu`: سال Proleptic؛ معمولاً انتخاب مناسب برای نمایش و Parse سال تقویمی در کاربردهای عمومی.
- `YYYY`: سال هفته‌ای (Week-Based-Year) که با تقویم هفته‌ای ISO ارتباط دارد.

اشتباه رایج این است که `yyyy` را Week-Based-Year بدانیم؛ این نادرست است. نماد بزرگ `Y` برای Week-Based-Year استفاده می‌شود.

</details>

### سؤال ۶۴. چرا `DateTimeFormatter` نسبت به `SimpleDateFormat` برای استفاده مشترک بین Threadها مناسب‌تر است؟

<details>
<summary>نمایش پاسخ</summary>

`DateTimeFormatter` Immutable و Thread-Safe است و می‌توان یک نمونه مشترک از آن را بین Threadها استفاده کرد. `SimpleDateFormat` Mutable و غیر Thread-Safe است؛ استفاده هم‌زمان از یک Instance آن بدون Synchronization می‌تواند نتایج نادرست ایجاد کند.

</details>

### سؤال ۶۵. هنگام تبدیل `LocalDateTime` به `ZonedDateTime` در زمان تغییر ساعت تابستانی چه اتفاقی ممکن است رخ دهد؟

<details>
<summary>نمایش پاسخ</summary>

در DST Gap ممکن است ساعت محلی اصلاً وجود نداشته باشد. `atZone()` معمولاً زمان را به جلو، به اندازه فاصله Gap، جابه‌جا می‌کند.

در DST Overlap یک ساعت محلی ممکن است دو بار رخ دهد و دو Offset معتبر داشته باشد. API برای انتخاب Offset سیاست پیش‌فرض دارد و امکان انتخاب Offset دیگر نیز فراهم است.

اگر دقت زمانی حیاتی است، باید قواعد Zone و Transition را صریحاً بررسی کرد؛ نباید فرض کرد هر LocalDateTime به یک لحظه یکتا تبدیل می‌شود.

</details>

### سؤال ۶۶. چگونه یک `java.util.Date` قدیمی را به API جدید تبدیل می‌کنید؟

<details>
<summary>نمایش پاسخ</summary>

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Instant instant = legacyDate.toInstant();

Date dateAgain = Date.from(instant);
```

</div>


تبدیل از طریق `Instant` روشن‌تر است. نباید برای تبدیل عمومی روی `getYear()` و `getMonth()` قدیمی تکیه کرد؛ این متدها رفتارهای قدیمی و گیج‌کننده دارند و ماه نیز در API قدیمی از صفر شروع می‌شود.

</details>

---

## بخش ۱۱ — CompletableFuture

### سؤال ۶۷. `CompletableFuture` چه نوع وضعیت اصلی‌ای برای نگهداری نتیجه دارد و Completionهای وابسته چه نقشی دارند؟

<details>
<summary>نمایش پاسخ</summary>

در پیاده‌سازی OpenJDK Java 8، یک فیلد `volatile` برای نگهداری وضعیت نتیجه وجود دارد. نتیجه می‌تواند مقدار عادی یا نمایشی از تکمیل Exceptionally باشد. عملیات وابسته نیز به‌صورت Nodeهایی به Future متصل می‌شوند و پس از تکمیل منبع اجرا می‌گردند.

این توصیف مربوط به جزئیات پیاده‌سازی OpenJDK است؛ کد برنامه نباید به ساختار داخلی آن وابسته شود.

</details>

### سؤال ۶۸. تفاوت `thenApply()` و `thenApplyAsync()` چیست؟

<details>
<summary>نمایش پاسخ</summary>

`thenApply()` معمولاً تابع را در Threadای اجرا می‌کند که Future قبلی را تکمیل می‌کند؛ اگر Future از قبل تکمیل شده باشد، ممکن است تابع در Thread فراخواننده اجرا شود.

`thenApplyAsync()` اجرا را به Executor ارسال می‌کند. در صورت مشخص نکردن Executor، معمولاً از `ForkJoinPool.commonPool()` استفاده می‌شود؛ جزئیات اجرایی در شرایط خاص مانند Parallelism بسیار پایین می‌تواند تفاوت داشته باشد.

</details>

### سؤال ۶۹. چه زمانی باید از `thenCompose()` به‌جای `thenApply()` استفاده کرد؟

<details>
<summary>نمایش پاسخ</summary>

اگر تابع مرحله بعد خودش یک `CompletableFuture<U>` برمی‌گرداند، `thenCompose()` برای Flatten کردن Future تو در تو مناسب است.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<User> userFuture = idFuture
 .thenCompose(id -> loadUserAsync(id));
```

</div>


با `thenApply()` نتیجه به شکل `CompletableFuture<CompletableFuture<User>>` می‌شود.

</details>

### سؤال ۷۰. `thenCombine()` چه مسئله‌ای را حل می‌کند؟

<details>
<summary>نمایش پاسخ</summary>

وقتی دو Future مستقل داریم و پس از تکمیل هر دو باید نتایج آن‌ها را با هم ترکیب کنیم، از `thenCombine()` استفاده می‌کنیم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
a.thenCombine(b, (x, y) -> combine(x, y));
```

</div>


تابع ترکیب پس از در دسترس قرار گرفتن نتیجه هر دو Stage اجرا می‌شود.

</details>

### سؤال ۷۱. تفاوت خروجی `allOf()` و `anyOf()` چیست؟

<details>
<summary>نمایش پاسخ</summary>

`allOf()` یک `CompletableFuture<Void>` برمی‌گرداند و برای هماهنگی تکمیل چند Future به‌کار می‌رود. نتیجه‌های Futureهای اصلی را مستقیماً برنمی‌گرداند؛ باید Reference آن‌ها را نگه دارید و پس از تکمیل، نتیجه هرکدام را جداگانه با `join()` بگیرید.

`anyOf()` یک `CompletableFuture<Object>` برمی‌گرداند که با تکمیل یکی از ورودی‌ها تکمیل می‌شود؛ نتیجه آن معمولاً نیازمند Cast به نوع موردنظر است.

</details>

### سؤال ۷۲. آیا `CompletableFuture.allOf()` به محض شکست اولین Future فوراً تکمیل می‌شود؟

<details>
<summary>نمایش پاسخ</summary>

نباید `allOf()` را یک Fail-Fast واقعی فرض کرد. رفتار آن این است که پس از تکمیل همه Futureهای ورودی، اگر حداقل یکی Exceptionally تکمیل شده باشد، Future ترکیبی نیز Exceptionally تکمیل می‌شود.

برای جمع‌آوری و بررسی خطاهای هر عملیات، Reference مربوط به Futureهای جداگانه را حفظ کنید و در صورت نیاز هرکدام را مستقل بررسی کنید.

</details>

### سؤال ۷۳. تفاوت `exceptionally()`، `handle()` و `whenComplete()` چیست؟

<details>
<summary>نمایش پاسخ</summary>

- `exceptionally`: فقط در مسیر Exception اجرا می‌شود و می‌تواند مقدار جایگزین تولید کند.
- `handle`: هم در موفقیت و هم در شکست اجرا می‌شود و می‌تواند نتیجه را به مقدار جدید تبدیل کند یا Exception را مدیریت کند.
- `whenComplete`: برای مشاهده نتیجه/خطا و کارهایی مانند Logging مناسب است؛ در حالت عادی نتیجه یا خطای اصلی را حفظ می‌کند. اگر خود Action مربوط به `whenComplete` خطا بدهد، قواعد استثنایی زنجیره نیز باید در نظر گرفته شود.

</details>

### سؤال ۷۴. آیا `cancel(true)` روی CompletableFuture حاصل از `supplyAsync()` الزاماً Thread اجراکننده را Interrupt می‌کند؟

<details>
<summary>نمایش پاسخ</summary>

خیر. Cancellation در CompletableFuture وضعیت خود Future را به حالت لغوشده منتقل می‌کند، اما تضمین نمی‌کند Task در حال اجرا Interrupt شود یا متوقف گردد. برای توقف واقعی عملیات باید سازوکار Cancellation را در منطق Task و Executor به‌صورت جداگانه طراحی کنید.

</details>

### سؤال ۷۵. سناریوی زیر چرا می‌تواند Deadlock ایجاد کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
ExecutorService pool = Executors.newSingleThreadExecutor();

CompletableFuture<String> outer = CompletableFuture.supplyAsync(() -> {
 return CompletableFuture.supplyAsync(() -> "done", pool).join();
}, pool);

System.out.println(outer.join());
```

</div>


<details>
<summary>نمایش پاسخ</summary>

Task بیرونی تنها Thread موجود در Pool را اشغال کرده و داخل همان Thread منتظر Future داخلی می‌ماند. اما Task داخلی نیز برای اجرا به همان Pool تک‌Threadی نیاز دارد و در صف منتظر می‌ماند. چون Thread آزاد نیست، Task داخلی اجرا نمی‌شود و Task بیرونی نیز منتظر آن است؛ در نتیجه Deadlock رخ می‌دهد.

راه‌حل‌ها شامل استفاده از Executor جداگانه برای کار داخلی، پرهیز از Blocking درون همان Pool یا بازطراحی زنجیره به شکل غیرمسدودکننده با `thenCompose()` است.

</details>

### سؤال ۷۶. چرا اجرای عملیات Blocking روی Common Pool می‌تواند خطرناک باشد؟

<details>
<summary>نمایش پاسخ</summary>

Common Pool برای اجرای کارهای Fork/Join و عملیات‌های کوتاه و قابل تقسیم طراحی شده است. اگر تعداد زیادی Task مسدودکننده مانند I/O طولانی روی آن اجرا شوند، Workerها در انتظار می‌مانند و ظرفیت اجرای سایر کارها کاهش پیدا می‌کند.

برای عملیات Blocking معمولاً Executor اختصاصی با ظرفیت و سیاست صف مناسب انتخاب می‌شود.

</details>

---

## بخش ۱۲ — متدهای جدید Map در Java 8

### سؤال ۷۷. رفتار `computeIfAbsent()` در سه حالت زیر چیست؟

1. Key وجود ندارد و تابع مقدار غیرnull برمی‌گرداند.
2. Key وجود ندارد و تابع null برمی‌گرداند.
3. Key از قبل دارای مقدار غیرnull است.

<details>
<summary>نمایش پاسخ</summary>

1. مقدار محاسبه می‌شود، در Map قرار می‌گیرد و برگردانده می‌شود.
2. هیچ Mapping جدیدی درج نمی‌شود و نتیجه null است.
3. تابع Mapping اجرا نمی‌شود و مقدار فعلی برگردانده می‌شود.

اگر Key وجود داشته باشد اما مقدار آن null باشد، در Mapهایی مانند HashMap، این وضعیت برای `computeIfAbsent` مشابه نبودن Mapping در نظر گرفته می‌شود و تابع اجرا می‌شود.

</details>

### سؤال ۷۸. رفتار `Map.merge()` در صورت نبودن Key، وجود Key و بازگشت null از Remapping Function چیست؟

<details>
<summary>نمایش پاسخ</summary>

- اگر Key وجود نداشته باشد یا به‌صورت مؤثر مقدار null داشته باشد، مقدار ورودی غیرnull درج می‌شود.
- اگر Key دارای مقدار غیرnull باشد، Remapping Function با مقدار قدیمی و مقدار ورودی اجرا می‌شود.
- اگر Remapping Function مقدار null برگرداند، Mapping حذف می‌شود.

نکته مهم: **خود مقدار ورودی `value` به `merge()` نباید null باشد** و در صورت null بودن، `NullPointerException` رخ می‌دهد. این موضوع با بازگشت null از Remapping Function متفاوت است.

</details>

### سؤال ۷۹. آیا کد زیر Key را حذف می‌کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
map.merge("A", null, (oldValue, newValue) -> oldValue);
```

</div>


<details>
<summary>نمایش پاسخ</summary>

این کد به‌جای حذف Key، به دلیل null بودن مقدار ورودی `merge`، باعث `NullPointerException` می‌شود. برای حذف از طریق `merge` باید Remapping Function مقدار null برگرداند؛ مثلاً:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
map.merge("A", 1, (oldValue, newValue) -> null);
```

</div>


</details>

### سؤال ۸۰. تفاوت `computeIfPresent()` و `compute()` چیست؟

<details>
<summary>نمایش پاسخ</summary>

`computeIfPresent()` فقط وقتی اجرا می‌شود که Key دارای مقدار غیرnull باشد.

`compute()` برای Key چه موجود باشد و چه نباشد تابع را اجرا می‌کند و مقدار قدیمی را به آن می‌دهد؛ اگر Mapping وجود نداشته باشد مقدار قدیمی null است. در هر دو روش، بازگشت null می‌تواند باعث حذف Mapping شود.

</details>

### سؤال ۸۱. چرا کد زیر مقدار جدید را در Map ذخیره نمی‌کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
map.getOrDefault("users", new ArrayList<>()).add("Ali");
```

</div>


<details>
<summary>نمایش پاسخ</summary>

اگر Key وجود نداشته باشد، یک ArrayList جدید به‌عنوان مقدار پیش‌فرض ساخته و برگردانده می‌شود؛ اما `getOrDefault()` آن را داخل Map درج نمی‌کند. عنصر به List موقتی اضافه می‌شود و پس از پایان عبارت، Reference آن از دست می‌رود.

برای ساخت و درج List در صورت نبودن Key از این روش استفاده کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
map.computeIfAbsent("users", key -> new ArrayList<>()).add("Ali");
```

</div>


</details>

### سؤال ۸۲. آیا متدهای پیش‌فرض Map روی HashMap عملیات Thread-Safe یا Atomic ایجاد می‌کنند؟

<details>
<summary>نمایش پاسخ</summary>

خیر. وجود Default Method به معنی Thread-Safe بودن پیاده‌سازی نیست. `HashMap` برای دسترسی هم‌زمان بدون Synchronization طراحی نشده است. برای سناریوهای Concurrent باید از ساختار مناسب مانند `ConcurrentHashMap` و قراردادهای Atomic مربوط به آن استفاده کرد.

</details>

---

## بخش ۱۳ — سایر قابلیت‌های Java 8

### سؤال ۸۳. Repeating Annotation چیست و `getAnnotationsByType()` چه تفاوتی با `getAnnotation()` دارد؟

<details>
<summary>نمایش پاسخ</summary>

Repeating Annotation اجازه می‌دهد یک نوع Annotation چند بار روی یک Element قرار گیرد. معمولاً یک Container Annotation با `@Repeatable` معرفی می‌شود.

`getAnnotationsByType(RepeatedAnnotation.class)` Annotationهای تکرارشده را به‌صورت مستقیم برمی‌گرداند؛ درحالی‌که `getAnnotation(Container.class)` خود Container را بازیابی می‌کند.

</details>

### سؤال ۸۴. `ElementType.TYPE_USE` چه قابلیتی ایجاد می‌کند؟ آیا خود Java 8 الزاماً این Annotationها را اجرا می‌کند؟

<details>
<summary>نمایش پاسخ</summary>

`TYPE_USE` اجازه می‌دهد Annotation روی محل استفاده از Type، از جمله آرگومان Generic یا نوع مؤلفه آرایه، قرار گیرد.

Java 8 صرفاً امکان نگهداری و دسترسی به این Annotationها را فراهم می‌کند و به‌تنهایی قوانین Nullability را اجرا نمی‌کند. ابزارهایی مانند Checker Framework یا NullAway می‌توانند تحلیل ایستا انجام دهند.

</details>

### سؤال ۸۵. گزینه کامپایل `-parameters` چه اثری بر Reflection دارد؟

<details>
<summary>نمایش پاسخ</summary>

با کامپایل کلاس همراه `-parameters`، نام واقعی پارامترهای متد در Metadata کلاس ذخیره می‌شود و Reflection می‌تواند آن‌ها را از طریق `Parameter.getName()` بازیابی کند. بدون این گزینه معمولاً نام‌هایی مانند `arg0` برگردانده می‌شود.

</details>

### سؤال ۸۶. تفاوت Base64 Standard، URL-safe و MIME چیست؟

<details>
<summary>نمایش پاسخ</summary>

- Standard از الفبای معمول Base64 با `+` و `/` استفاده می‌کند.
- URL-safe از `-` و `_` استفاده می‌کند تا برای قرار گرفتن در URL مناسب‌تر باشد.
- MIME می‌تواند خروجی را با Line Breakهای مناسب قالب MIME تولید کند.

برای داده‌های Base64 داخل URL یا ساختارهایی مانند بعضی بخش‌های JWT معمولاً Encoder نوع URL-safe مناسب است.

</details>

### سؤال ۸۷. تفاوت `String.chars()` و `String.codePoints()` چیست؟

<details>
<summary>نمایش پاسخ</summary>

`chars()` یک IntStream از UTF-16 Code Unitها تولید می‌کند. بعضی کاراکترهای Unicode خارج از محدوده Basic Multilingual Plane با دو Code Unit نمایش داده می‌شوند.

`codePoints()` یک IntStream از Unicode Code Pointها تولید می‌کند و برای پیمایش منطقی کاراکترهای Unicode مناسب‌تر است.

</details>

### سؤال ۸۸. وضعیت Nashorn در نسخه‌های Java 11 و Java 15 چه بود؟

<details>
<summary>نمایش پاسخ</summary>

Nashorn در Java 11 Deprecated شد و در Java 15 از JDK حذف شد. بنابراین در پروژه‌های جدید نباید روی وجود آن در JDKهای جدید حساب کرد. برای اجرای JavaScript در اکوسیستم JVM می‌توان گزینه‌هایی مانند GraalJS را بررسی کرد.

</details>

---

## بخش ۱۴ — Parallel Streams و ForkJoinPool

### سؤال ۸۹. `Spliterator.trySplit()` چه کاری انجام می‌دهد و چرا کیفیت Split روی عملکرد Parallel Stream اثر دارد؟

<details>
<summary>نمایش پاسخ</summary>

`trySplit()` تلاش می‌کند بخشی از عناصر را جدا کرده و به‌صورت Spliterator جدید برگرداند. اگر منبع به‌خوبی و با هزینه کم تقسیم شود، Taskهای موازی می‌توانند کار متعادل‌تری انجام دهند.

اگر تقسیم‌بندی پرهزینه یا نامتوازن باشد، سربار Split و ادغام نتایج ممکن است از سود Parallelism بیشتر شود.

</details>

### سؤال ۹۰. چرا ArrayList و آرایه‌ها معمولاً Sourceهای مناسبی برای Parallel Stream هستند؟

<details>
<summary>نمایش پاسخ</summary>

دسترسی مبتنی بر Index دارند و Spliterator آن‌ها می‌تواند معمولاً با تقسیم از نقطه میانی، بخش‌های تقریباً مساوی ایجاد کند. این روش هزینه تقسیم‌بندی کمی دارد و برای توزیع کار میان Threadها مناسب است.

</details>

### سؤال ۹۱. چرا Parallel Stream روی LinkedList ممکن است از Stream ترتیبی کندتر باشد؟

<details>
<summary>نمایش پاسخ</summary>

LinkedList دسترسی تصادفی سریع ندارد. تقسیم یک بازه از عناصر ممکن است نیازمند پیمایش و ایجاد Batch باشد. بنابراین هزینه Split، مدیریت Taskها و ادغام نتایج می‌تواند از سود اجرای موازی بیشتر شود. نتیجه واقعی به اندازه داده و نوع عملیات نیز بستگی دارد و باید اندازه‌گیری شود.

</details>

### سؤال ۹۲. Common Pool معمولاً توسط چه قابلیت‌هایی استفاده می‌شود و چگونه می‌توان Parallelism آن را تنظیم کرد؟

<details>
<summary>نمایش پاسخ</summary>

Parallel Streamها و عملیات Async مربوط به CompletableFuture در صورت نداشتن Executor مشخص معمولاً از `ForkJoinPool.commonPool()` استفاده می‌کنند.

می‌توان Parallelism را با Property زیر تنظیم کرد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
-Djava.util.concurrent.ForkJoinPool.common.parallelism=N
```

</div>


مقدار پیش‌فرض معمولاً بر مبنای تعداد پردازنده‌های در دسترس و عموماً یک واحد کمتر از آن است؛ جزئیات دقیق به نسخه و شرایط Runtime وابسته است.

</details>

### سؤال ۹۳. Work-Stealing در ForkJoinPool چه مفهومی دارد؟

<details>
<summary>نمایش پاسخ</summary>

هر Worker Thread می‌تواند Taskهای خودش را در Deque نگهداری کند. Thread بیکار می‌تواند Taskهایی را از صف Threadهای دیگر بردارد و اجرا کند. این سازوکار به توزیع بهتر کار و استفاده از ظرفیت Threadهای بیکار کمک می‌کند.

</details>

### سؤال ۹۴. چرا `distinct()`، `sorted()` و بعضی عملیات Slice در Parallel می‌توانند سرعت را کاهش دهند؟

<details>
<summary>نمایش پاسخ</summary>

این عملیات‌ها ممکن است به هماهنگی میان بخش‌های مختلف، نگهداری وضعیت، جمع‌آوری عناصر یا Barrier نیاز داشته باشند. چنین مراحلی می‌توانند موازی‌سازی را محدود کنند و هزینه ادغام نتایج را افزایش دهند.

</details>

### سؤال ۹۵. متد `unordered()` چه زمانی می‌تواند عملکرد Parallel Stream را بهتر کند؟

<details>
<summary>نمایش پاسخ</summary>

وقتی ترتیب Encounter برای نتیجه موردنیاز نیست، `unordered()` این محدودیت را از Pipeline برمی‌دارد. این کار می‌تواند اجرای بعضی عملیات‌ها مانند `distinct()` یا `limit()` را در حالت Parallel ساده‌تر کند.

نباید آن را بدون بررسی قرارداد خروجی استفاده کرد؛ اگر ترتیب برای نتیجه مهم باشد، حذف آن اشتباه است.

</details>

### سؤال ۹۶. حداقل پنج موقعیت نام ببرید که Parallel Stream احتمالاً انتخاب مناسبی نیست.

<details>
<summary>نمایش پاسخ</summary>

نمونه‌ها:

1. مجموعه داده بسیار کوچک است و سربار Taskها از سود موازی‌سازی بیشتر می‌شود.
2. عملیات شامل I/O یا انتظار Blocking است.
3. Lambdaها وضعیت مشترک Mutable را بدون هماهنگی تغییر می‌دهند.
4. منبع داده به‌خوبی قابل تقسیم نیست.
5. عملیات Stateful و پرهزینه مانند Sort بخش عمده زمان را می‌گیرد.
6. سرویس حساس به Latency از Common Pool مشترک با بخش‌های دیگر برنامه استفاده می‌کند.

تصمیم نهایی باید با Benchmark روی داده و محیط واقعی گرفته شود.

</details>

---

## بخش ۱۵ — سناریوهای ترکیبی و سؤالات Production

### سؤال ۹۷. این کد را بررسی کنید. چه مشکلی دارد و نسخه بهتر چیست؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Optional<User> user = findUser(id);
User result = user.orElse(createDefaultUserFromDatabase());
```

</div>


<details>
<summary>نمایش پاسخ</summary>

آرگومان `orElse()` قبل از فراخوانی متد ارزیابی می‌شود؛ بنابراین حتی اگر User پیدا شده باشد، `createDefaultUserFromDatabase()` اجرا می‌شود.

نسخه بهتر:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
User result = user.orElseGet(this::createDefaultUserFromDatabase);
```

</div>


در این حالت ساخت User پیش‌فرض فقط هنگامی انجام می‌شود که Optional خالی باشد.

</details>

### سؤال ۹۸. این کد چرا ممکن است نتیجه نادرست یا غیرقابل‌پیش‌بینی بدهد؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
List<Integer> result = numbers.parallelStream()
 .peek(sharedList::add)
 .collect(Collectors.toList());
```

</div>


<details>
<summary>نمایش پاسخ</summary>

`sharedList` از چند Thread به‌صورت هم‌زمان تغییر می‌کند. اگر List از نوعی مانند ArrayList باشد، Thread-Safe نیست و Race Condition ممکن است رخ دهد. همچنین `peek` برای Side Effect طراحی نشده است.

اگر هدف ساخت نتیجه است، همان Collector نهایی کافی است و باید از تغییر وضعیت مشترک در `peek` اجتناب کرد.

</details>

### سؤال ۹۹. در این کد چرا ممکن است N+1 Query رخ دهد؟ راه‌حل‌های مناسب چیست؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
List<Order> orders = orderRepository.findAll();

for (Order order : orders) {
 System.out.println(order.getCustomer().getName());
}
```

</div>


<details>
<summary>نمایش پاسخ</summary>

اگر رابطه `Order.customer` به‌صورت Lazy بارگذاری شود، دسترسی به Customer هر Order می‌تواند Query جداگانه‌ای ایجاد کند. در نتیجه ممکن است یک Query برای سفارش‌ها و N Query برای Customerها اجرا شود.

راه‌حل‌ها شامل استفاده هدفمند از `JOIN FETCH` در JPQL، `EntityGraph`، Projection یا Batch Fetching است. انتخاب مناسب به اندازه داده، Pagination و نوع رابطه بستگی دارد.

</details>

### سؤال ۱۰۰. چرا استفاده از `parallelStream()` برای فراخوانی یک سرویس HTTP خارجی می‌تواند طراحی بدی باشد؟

<details>
<summary>نمایش پاسخ</summary>

درخواست HTTP عملیاتی Blocking و وابسته به شبکه است. اجرای تعداد زیادی درخواست روی Common Pool می‌تواند Workerها را در انتظار نگه دارد و بر سایر عملیات‌هایی که از همان Pool استفاده می‌کنند اثر بگذارد.

برای I/O بهتر است از Client غیرمسدودکننده یا Executor اختصاصی با محدودیت هم‌زمانی، Timeout، Retry و کنترل Backpressure استفاده شود.

</details>

### سؤال ۱۰۱. یک Collector اشتباه نوشته شده که در Combiner هر بار List جدید می‌سازد چه پیامد احتمالی دارد؟

<details>
<summary>نمایش پاسخ</summary>

اگر در هر مرحله Combine، همه عناصر دو List در یک List جدید کپی شوند، Allocation و Copyهای تکراری افزایش می‌یابد. در سناریوهای ادغام نامناسب، هزینه می‌تواند به‌شدت رشد کند و حتی رفتار نزدیک به O(n²) ایجاد شود.

الگوی رایج و کارآمد این است که یکی از Accumulatorها تغییر کند و همان بازگردانده شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
(left, right) -> {
 left.addAll(right);
 return left;
}
```

</div>


البته قرارداد Collector و عدم اشتراک ناامن Accumulatorها باید رعایت شود.

</details>

### سؤال ۱۰۲. برای انتخاب بین Stream ترتیبی و موازی، چه معیارهایی را باید اندازه‌گیری کنید؟

<details>
<summary>نمایش پاسخ</summary>

حداقل این موارد را بررسی کنید:

- اندازه و توزیع داده‌ها.
- هزینه واقعی عملیات روی هر عنصر.
- کیفیت تقسیم‌بندی منبع داده.
- سربار Fork/Join و ادغام نتایج.
- مصرف CPU، حافظه و تعداد Allocationها.
- Contention و استفاده سایر بخش‌های برنامه از Common Pool.
- Latency و Throughput در بار واقعی.

برای نتیجه قابل‌اعتماد از Benchmark مناسب، مانند JMH، استفاده کنید و فقط به یک اجرای دستی زمان‌گیری‌شده اکتفا نکنید.

</details>

---

## بخش ۱۶ — سؤالات کدنویسی کوتاه

### سؤال ۱۰۳. با Java 8 یک Word Counter با استفاده از `Map.merge()` بنویسید.

<details>
<summary>نمایش پاسخ</summary>

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Map<String, Integer> counts = new HashMap<>();

for (String word : words) {
 counts.merge(word, 1, Integer::sum);
}
```

</div>


اگر کلمه وجود نداشته باشد مقدار ۱ درج می‌شود؛ در غیر این صورت مقدار قبلی با ۱ جمع می‌شود.

</details>

### سؤال ۱۰۴. با Stream یک Map از نام کارمند به حقوق او بسازید؛ در صورت تکراری بودن نام، بیشترین حقوق را نگه دارید.

<details>
<summary>نمایش پاسخ</summary>

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Map<String, Integer> salaryByName = employees.stream()
 .collect(Collectors.toMap(
  Employee::getName,
  Employee::getSalary,
  Integer::max
 ));
```

</div>


Merge Function مقدار قدیمی و جدید را دریافت می‌کند و مقدار بزرگ‌تر را نگه می‌دارد.

</details>

### سؤال ۱۰۵. فهرستی از رشته‌ها را با Stream به Map طول رشته به فهرست رشته‌ها تبدیل کنید.

<details>
<summary>نمایش پاسخ</summary>

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Map<Integer, List<String>> byLength = words.stream()
 .collect(Collectors.groupingBy(String::length));
```

</div>


Classifier طول هر رشته را به‌عنوان Key گروه انتخاب می‌کند.

</details>

### سؤال ۱۰۶. یک تابع بنویسید که با `Optional` مقدار null را به رشته خالی تبدیل کند و فاصله‌های ابتدا و انتهای متن را حذف کند.

<details>
<summary>نمایش پاسخ</summary>

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String normalized = Optional.ofNullable(input)
 .map(String::trim)
 .orElse("");
```

</div>


اگر `input` برابر null باشد، خروجی رشته خالی است؛ در غیر این صورت `trim()` اجرا می‌شود.

</details>

### سؤال ۱۰۷. با `CompletableFuture` دو محاسبه مستقل را اجرا کنید و پس از تکمیل هر دو، مجموع نتیجه‌ها را به دست آورید.

<details>
<summary>نمایش پاسخ</summary>

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<Integer> first =
 CompletableFuture.supplyAsync(() -> calculateFirst());

CompletableFuture<Integer> second =
 CompletableFuture.supplyAsync(() -> calculateSecond());

CompletableFuture<Integer> total =
 first.thenCombine(second, Integer::sum);

Integer result = total.join();
```

</div>


برای کد Production بهتر است Executor مناسب به‌صورت صریح انتخاب شود، به‌خصوص اگر محاسبات Blocking باشند.

</details>

### سؤال ۱۰۸. با Java 8 بررسی کنید آیا حداقل یک رشته در List خالی نیست.

<details>
<summary>نمایش پاسخ</summary>

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
boolean hasNonEmpty = words.stream()
 .anyMatch(s -> s != null && !s.isEmpty());
```

</div>


`anyMatch` Short-Circuit است و به محض یافتن یک مورد مطابق شرط می‌تواند متوقف شود.

</details>

---

## بخش ۱۷ — سؤالات جمع‌بندی شفاهی مصاحبه

### سؤال ۱۰۹. اگر مصاحبه‌کننده بپرسد «آیا Lambda از نظر عملکرد همیشه بهتر از Anonymous Class است؟» چه پاسخی می‌دهید؟

<details>
<summary>نمایش پاسخ</summary>

نباید پاسخ مطلق داد. Lambdaها در Java 8 از `invokedynamic` و LambdaMetafactory استفاده می‌کنند و از نظر ساختار Bytecode و Linking با Anonymous Class متفاوت‌اند. اما عملکرد واقعی به Capture، تعداد فراخوانی، JIT، Allocation، نوع عملیات و نسخه JVM بستگی دارد. باید در سناریوی واقعی Benchmark کرد.

</details>

### سؤال ۱۱۰. اگر یک Stream در حالت Sequential درست کار کند ولی در حالت Parallel نتیجه نادرست بدهد، چه مواردی را بررسی می‌کنید؟

<details>
<summary>نمایش پاسخ</summary>

موارد زیر را بررسی می‌کنم:

1. وجود Shared Mutable State در Lambdaها.
2. Thread-Safe بودن Accumulator یا Collector.
3. Associative بودن عملیات Reduce.
4. صحت Identity و Combiner.
5. وابستگی منطق به ترتیب Encounter.
6. وجود Side Effectهای وابسته به ترتیب اجرا.

بسیاری از باگ‌های Parallel ناشی از نقض همین قراردادها هستند.

</details>

### سؤال ۱۱۱. اگر سرویس Spring شما تعداد زیادی `CompletableFuture` دارد، چه خطرهایی را در Production بررسی می‌کنید؟

<details>
<summary>نمایش پاسخ</summary>

- اجرای عملیات Blocking روی Common Pool.
- اندازه و ظرفیت Executorها و سیاست صف.
- Timeout و مدیریت خطا.
- رفتار Cancellation و امکان توقف واقعی عملیات.
- Deadlock ناشی از انتظار Blocking در همان Executor.
- محدود کردن تعداد درخواست‌های هم‌زمان به سرویس‌های وابسته.
- ثبت Trace و Logging مناسب برای زنجیره‌های Async.

</details>

### سؤال ۱۱۲. اگر در Code Review با `Collectors.toMap()` روبه‌رو شوید، چه سه موضوعی را بررسی می‌کنید؟

<details>
<summary>نمایش پاسخ</summary>

1. آیا Keyها یکتا هستند یا Merge Function لازم است؟
2. آیا Value ممکن است null باشد؟ چون `toMap` با Value null مشکل دارد.
3. آیا نوع Map و ترتیب آن اهمیت دارد؟ اگر لازم است، باید Supplier مناسب مانند `LinkedHashMap::new` ارائه شود.

همچنین باید بررسی شود که Key و Value از نظر منطق برنامه مناسب و پایدار هستند.

</details>

### سؤال ۱۱۳. اگر یک برنامه Java 8 از Nashorn، `Optional.stream()` یا `Collectors.toUnmodifiableList()` استفاده کند، چه ایرادی ممکن است وجود داشته باشد؟

<details>
<summary>نمایش پاسخ</summary>

این قابلیت‌ها متعلق به نسخه‌های بعد از Java 8 یا در مورد Nashorn وابسته به نسخه‌های قدیمی JDK هستند:

- `Optional.stream()` از Java 9 اضافه شد.
- `Collectors.toUnmodifiableList()` از Java 10 اضافه شد.
- Nashorn در Java 11 Deprecated و در Java 15 حذف شد.

اگر هدف سازگاری با Java 8 است، باید از APIهای موجود در Java 8 استفاده کرد یا نسخه هدف پروژه را ارتقا داد.

</details>

### سؤال ۱۱۴. سه اشتباه رایج در درک DateTime API را نام ببرید.

<details>
<summary>نمایش پاسخ</summary>

1. فراموش کردن اینکه کلاس‌های `java.time` Immutable هستند و خروجی `plus` یا `minus` باید ذخیره شود.
2. اشتباه گرفتن `yyyy` با `YYYY`؛ اولی Year-of-Era و دومی Week-Based-Year است.
3. فرض اینکه هر `LocalDateTime` در یک Zone به یک لحظه یکتا تبدیل می‌شود؛ DST Gap و Overlap می‌توانند این فرض را نقض کنند.

</details>

### سؤال ۱۱۵. مهم‌ترین اصل طراحی برای استفاده ایمن از Java 8 Streams و CompletableFuture در Production چیست؟

<details>
<summary>نمایش پاسخ</summary>

قراردادهای اجرایی را شفاف نگه دارید: از Side Effect و Shared Mutable State در Streamها اجتناب کنید، Parallelism را بر اساس Benchmark انتخاب کنید، عملیات Blocking را روی Executor مناسب اجرا کنید، قراردادهای Reduce و Collector را رعایت کنید و برای Async Flow مدیریت خطا، Timeout، ظرفیت و Cancellation داشته باشید.

</details>

---

## پایان آزمون

**تعداد سؤال‌ها: ۱۱۵**

پیشنهاد می‌شود آزمون را در چند نوبت انجام دهید:

- نوبت اول: سؤالات ۱ تا ۴۲ — Lambda، Interface و Stream
- نوبت دوم: سؤالات ۴۳ تا ۸۸ — Collector، Optional، Date/Time و سایر APIها
- نوبت سوم: سؤالات ۸۹ تا ۱۱۵ — Parallel، سناریوهای Production و کدنویسی

برای آمادگی مصاحبه، سعی کنید قبل از باز کردن پاسخ، جواب هر سؤال را با صدای بلند و همراه با مثال توضیح دهید.
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
