<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# آموزش `CompletableFuture` در Java

`CompletableFuture<T>` یکی از مهم‌ترین قابلیت‌های Java 8 برای برنامه‌نویسی asynchronous است. این کلاس هم `Future<T>` است و هم `CompletionStage<T>` را پیاده‌سازی می‌کند؛ یعنی هم می‌توانی منتظر نتیجه بمانی، هم می‌توانی زنجیره‌ای از عملیات async بسازی.

---

## ۱. چرا `CompletableFuture`؟

با `Future` قدیمی:

- فقط می‌توانستی `get()` بزنی و block شوی
- ترکیب دو Future سخت بود
- مدیریت خطا و زنجیره‌سازی عملیات نداشت
- نمی‌توانستی راحت بگویی «وقتی این تمام شد، آن را انجام بده»

با `CompletableFuture` می‌توانی:

- عملیات async بسازی
- نتیجه را transform کنی
- چند Future را ترکیب کنی
- خطا را handle کنی
- بدون block کردن، pipeline بسازی

---

## ۲. ساخت `CompletableFuture`

### ۲.۱ اجرای async با خروجی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> future =
 CompletableFuture.supplyAsync(() -> "Hello");
```

</div>


`supplyAsync` یک `Supplier<T>` می‌گیرد و در پس‌زمینه اجرا می‌کند.

### ۲.۲ اجرای async بدون خروجی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<Void> future =
 CompletableFuture.runAsync(() -> System.out.println("Running..."));
```

</div>


### ۲.۳ Future آماده

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> done =
 CompletableFuture.completedFuture("ready");
```

</div>


### ۲.۴ Future شکست‌خورده

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> failed =
 CompletableFuture.failedFuture(new RuntimeException("boom"));
```

</div>


> `failedFuture` از Java 9 اضافه شده؛ در Java 8 معادل آن معمولاً با `completeExceptionally` ساخته می‌شود.

---

## ۳. Executor پیش‌فرض و Executor سفارشی

اگر Executor ندهی، از `ForkJoinPool.commonPool()` استفاده می‌شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> f =
 CompletableFuture.supplyAsync(() -> "value");
```

</div>


برای کارهای Blocking I/O مثل HTTP call یا دیتابیس، Executor اختصاصی بده:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
ExecutorService pool = Executors.newFixedThreadPool(10);

CompletableFuture<String> f =
 CompletableFuture.supplyAsync(() -> callRemoteService(), pool);
```

</div>


⚠️ **مهم:** روی `commonPool` کار Blocking I/O انجام نده؛ می‌تواند کل pool را قفل کند.

---

## ۴. Transform کردن نتیجه

### ۴.۱ `thenApply`

نتیجه را تبدیل می‌کند: `T -> U`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> f =
 CompletableFuture.supplyAsync(() -> "ali");

CompletableFuture<String> upper =
 f.thenApply(String::toUpperCase); // "ALI"
```

</div>


### ۴.۲ `thenApplyAsync`

مثل `thenApply` است، ولی continuation را در یک thread دیگر اجرا می‌کند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> upper =
 f.thenApplyAsync(String::toUpperCase, pool);
```

</div>


### ۴.۳ `thenCompose`

وقتی تابع تو خودش یک `CompletableFuture` برمی‌گرداند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> userId =
 CompletableFuture.supplyAsync(() -> "123");

CompletableFuture<User> user =
 userId.thenCompose(id -> loadUserAsync(id));
```

</div>


تفاوت مهم:

| متد | تابع برمی‌گرداند | نتیجه |
|---|---|---|
| `thenApply` | `U` | `CompletableFuture<U>` |
| `thenCompose` | `CompletableFuture<U>` | `CompletableFuture<U>` بدون تودرتویی |

اگر اشتباهاً `thenApply` بزنی و تابع Future برگرداند، نتیجه می‌شود `CompletableFuture<CompletableFuture<U>>`.

---

## ۵. مصرف نتیجه

### ۵.۱ `thenAccept`

نتیجه را مصرف می‌کند و `Void` برمی‌گرداند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
f.thenAccept(System.out::println);
```

</div>


### ۵.۲ `thenRun`

اصلاً به نتیجه کاری ندارد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
f.thenRun(() -> System.out.println("done"));
```

</div>


---

## ۶. ترکیب دو Future

### ۶.۱ `thenCombine`

دو نتیجه مستقل را ترکیب می‌کند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> f1 =
 CompletableFuture.supplyAsync(() -> "Ali");

CompletableFuture<String> f2 =
 CompletableFuture.supplyAsync(() -> "Ahmadi");

CompletableFuture<String> full =
 f1.thenCombine(f2, (a, b) -> a + " " + b);
```

</div>


### ۶.۲ `thenAcceptBoth`

وقتی هر دو تمام شدند، Consumer اجرا می‌شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
f1.thenAcceptBoth(f2, (a, b) -> System.out.println(a + " " + b));
```

</div>


### ۶.۳ `runAfterBoth`

وقتی هر دو تمام شدند، Runnable اجرا می‌شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
f1.runAfterBoth(f2, () -> System.out.println("both done"));
```

</div>


---

## ۷. هر کدام که اول تمام شد: `applyToEither`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> f1 =
 CompletableFuture.supplyAsync(() -> "A");

CompletableFuture<String> f2 =
 CompletableFuture.supplyAsync(() -> "B");

CompletableFuture<String> first =
 f1.applyToEither(f2, result -> "first = " + result);
```

</div>


متدهای مشابه:

- `acceptEither`
- `runAfterEither`

---

## ۸. ترکیب چند Future: `allOf` و `anyOf`

### ۸.۱ `allOf`

منتظر می‌ماند همه تمام شوند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> "A");
CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> "B");
CompletableFuture<String> f3 = CompletableFuture.supplyAsync(() -> "C");

CompletableFuture<Void> all =
 CompletableFuture.allOf(f1, f2, f3);

CompletableFuture<List<String>> result =
 all.thenApply(v -> Stream.of(f1, f2, f3)
  .map(CompletableFuture::join)
  .collect(Collectors.toList()));
```

</div>


⚠️ `allOf` خودش `CompletableFuture<Void>` برمی‌گرداند. برای گرفتن نتیجه‌ها باید روی هر Future `join()` بزنی.

### ۸.۲ `anyOf`

هر کدام اول تمام شد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<Object> any =
 CompletableFuture.anyOf(f1, f2, f3);
```

</div>


چون Futureها نوع‌های مختلف می‌توانند داشته باشند، خروجی `Object` است.

---

## ۹. مدیریت خطا

### ۹.۱ `exceptionally`

مقدار fallback می‌دهد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> safe =
 future.exceptionally(ex -> "fallback");
```

</div>


### ۹.۲ `handle`

هم نتیجه و هم خطا را می‌بیند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> handled =
 future.handle((result, ex) ->
  ex != null ? "error" : result);
```

</div>


### ۹.۳ `whenComplete`

برای مشاهده نتیجه یا خطا، بدون تغییر خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
future.whenComplete((result, ex) -> {
 if (ex != null) {
  System.err.println("failed: " + ex);
 }
});
```

</div>


---

## ۱۰. گرفتن نتیجه: `join` و `get`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String value1 = future.join(); // unchecked exception
String value2 = future.get();  // checked exception
```

</div>


⚠️ `join()` و `get()` هر دو Blocking هستند. اگر هدف اصلی async است، تا جای ممکن از آن‌ها استفاده نکن و pipeline را با `thenApply` / `thenCompose` / `thenCombine` بساز.

---

## ۱۱. یک Pipeline واقعی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
ExecutorService pool = Executors.newFixedThreadPool(8);

CompletableFuture<OrderSummary> pipeline =
 CompletableFuture.supplyAsync(() -> loadOrder(orderId), pool)
  .thenCompose(order ->
   CompletableFuture.supplyAsync(
 () -> loadCustomer(order.getCustomerId()), pool))
  .thenCombine(
   CompletableFuture.supplyAsync(
 () -> loadInventory(orderId), pool),
   (customer, inventory) -> new OrderSummary(customer, inventory))
  .exceptionally(ex -> {
   System.err.println("pipeline failed: " + ex);
   return OrderSummary.empty();
  })
  .whenComplete((summary, ex) -> pool.shutdown());
```

</div>


این الگو برای ترکیب چند سرویس مستقل بسیار رایج است.

---

## ۱۲. تله‌های رایج

1. **Blocking در commonPool**  
   روی `ForkJoinPool.commonPool()` کار I/O Blocking انجام نده.

2. **استفاده از `thenApply` به‌جای `thenCompose`**  
   اگر تابع Future برمی‌گرداند، `thenCompose` بزن.

3. **فراموش کردن `join()` بعد از `allOf`**  
   `allOf` نتیجه‌ها را جمع نمی‌کند؛ فقط منتظر همه می‌ماند.

4. **`get()` / `join()` زودهنگام**  
   اگر بلافاصله بعد از ساخت Future بزنی، async بودن را از بین می‌بری.

5. **خطاها تا مرحله‌ی handler بعدی propagate می‌شوند**  
   اگر خطا handle نشود، مراحل بعدی skip می‌شوند.

6. **Java 8 `orTimeout` / `completeOnTimeout` ندارد**  
   این‌ها از Java 9 اضافه شده‌اند.

---

## ۱۳. Cheat Sheet

| نیاز | متد |
|---|---|
| ساخت async با خروجی | `supplyAsync` |
| ساخت async بدون خروجی | `runAsync` |
| تبدیل نتیجه | `thenApply` |
| تبدیل و flatten کردن Future | `thenCompose` |
| مصرف نتیجه | `thenAccept` |
| اجرا بعد از اتمام | `thenRun` |
| ترکیب دو نتیجه | `thenCombine` |
| هر کدام اول شد | `applyToEither` |
| همه تمام شوند | `allOf` |
| هر کدام اول شد | `anyOf` |
| خطا با fallback | `exceptionally` |
| خطا + نتیجه | `handle` |
| مشاهده بدون تغییر | `whenComplete` |
| گرفتن نتیجه Blocking | `join` / `get` |

---

## ۱۴. تمرین کوچک

این کد را کامل کن:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> f1 =
 CompletableFuture.supplyAsync(() -> "Ali");

CompletableFuture<String> f2 =
 CompletableFuture.supplyAsync(() -> "Ahmadi");

CompletableFuture<String> full =
 // اینجا باید f1 و f2 ترکیب شوند
```

</div>


پاسخ:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
CompletableFuture<String> full =
 f1.thenCombine(f2, (a, b) -> a + " " + b);
```

</div>


---

اگر بخواهی، می‌توانم بعد از این آموزش یک **تمرین ۱۰ سوالی با پاسخ**، یا یک **مثال واقعی Spring Boot با `CompletableFuture` برای صدا زدن چند API به‌صورت موازی** هم برایت بنویسم.
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
