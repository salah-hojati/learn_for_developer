

<!-- SOURCE: 0.md -->
# File: 0.md

# File: /pragraming/javaCore/RegularExpression/0.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


## 📚 ساختار پیشنهادی دوره

**بخش ۱ — مبانی**
1. Regex چیه و کجا به کار میاد
2. کلاس‌های `Pattern` و `Matcher` در جاوا
3. متدهای `matches()`, `find()`, `replaceAll()`, `split()`

**بخش ۲ — نحو پایه Regex**
4. کاراکترهای متنی و متاکاراکترها
5. کلاس‌های کاراکتری: `[abc]`, `[^abc]`, `\d \w \s` و معادل‌هاشون
6. کوانتیفایرها: `* + ? {n} {n,m}` و حالت‌های greedy/lazy/possessive
7. لنگرها: `^ $ \b \B`
8. گروه‌بندی `()` و انتخاب `|`
9. Backreference ها (`\1`) و گروه‌های named در جاوا (`(?<name>...)`)

**بخش ۳ — متوسط**
10. Lookahead و Lookbehind (`(?=)`, `(?!)`, `(?<=)`, `(?<!)`)
11. پرچم‌ها (Flags): `CASE_INSENSITIVE`, `MULTILINE`, `DOTALL`, `UNICODE_CASE`
12. Unicode در جاوا و `\p{...}`

**بخش ۴ — پیشرفته و کاربردی در جاوا**
13. `Pattern.compile` و کش کردن الگوها (performance)
14. `Matcher.group()`, `group(int)`, `start()`, `end()`
15. `appendReplacement` و `appendTail`
16. Atomic groups و possessive quantifiers
17. Catastrophic backtracking و راه‌های جلوگیری
18. Regex برای اعتبارسنجی (ایمیل، شماره، تاریخ و...)

**بخش ۵ — پروژه‌های عملی**
19. پارس کردن لاگ
20. اعتبارسنجی فرم
21. استخراج داده از HTML/JSON ساده
22. Refactor کردن regex های بد

---

### 🎯 پیشنهاد شروع

بیا **بخش ۱ رو همین الان با هم شروع کنیم**. من درس رو می‌دم، مثال جاوا می‌زنم، و آخرش ۲-۳ تا تمرین بهت می‌دم که خودت حل کنی و برام بفرستی تا بررسی کنیم.

---

**سوال قبل از شروع:**
- سطح فعلی‌ت از Regex چقدره؟ (هیچ / مبتدی / متوسط)
- هدف اصلیت چیه؟ (اعتبارسنجی، پردازش متن، مصاحبه شغلی، پروژه خاص)
- ترجیح می‌دی هر جلسه **کوتاه و فشرده** باشه یا **مفصل با تمرین زیاد**؟

جواب این ۳ تا رو بده تا دوره رو دقیقاً متناسب با تو بچینم. 🚀
</div>



<!-- SOURCE: 1.a.md -->
# File: 1.a.md

# File: /pragraming/javaCore/RegularExpression/1.a.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

عالی! 👌 پس پروفایل تو اینه:

- **سطح:** ناقص/پراکنده → نیاز به منظم‌سازی پایه‌ها
- **هدف:** اعتبارسنجی (validation) در جاوا
- **سبک:** تمرین‌محور، هر جلسه با تمرین زیاد

پس دوره رو **کوتاه‌تر و متمرکزتر روی اعتبارسنجی** می‌چینم و هر جلسه **۳ تا ۵ تمرین** داره. بریم!

---

# 🎓 جلسه ۱ — پایه‌ها و ذهنیت درست

## ۱.۱ Regex در جاوا چطور کار می‌کنه؟

سه راه اصلی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ۱. ساده و سریع (برای یک بار استفاده)
boolean ok = "abc123".matches("[a-z]+\\d+");

// ۲. وقتی چند بار استفاده می‌کنی (بهتر برای performance)
Pattern p = Pattern.compile("[a-z]+\\d+");
Matcher m = p.matcher("abc123");
boolean ok2 = m.matches();

// ۳. متدهای راحتی روی String
"a,b,c".split(",");
"hello".replaceAll("l", "L");
```

</div>


## ⚠️ نکته حیاتی #۱: `matches()` vs `find()`

این بزرگ‌ترین اشتباه مبتدی‌هاست:

| متد | معنی |
|-----|------|
| `matches()` | **کل** رشته باید با الگو مطابقت کنه |
| `find()` | الگو **جایی داخل** رشته پیدا بشه کافیه |

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Pattern p = Pattern.compile("\\d+");

p.matcher("123").matches();     // true  (کل رشته عدد)
p.matcher("abc123").matches();  // false (کل رشته عدد نیست)
p.matcher("abc123").find();     // true  (یه عدد داخلش هست)
```

</div>


👉 **برای اعتبارسنجی معمولاً `matches()` می‌خوای.** ولی `^...$` هم در `find()` همین کار رو می‌کنه.

## ⚠️ نکته حیاتی #۲: `\` در جاوا دو تاست

در Regex می‌نویسی `\d`، در جاوا باید بنویسی `"\\d"` چون `\` در String خودش escape character هست.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String regex = "\\d{3}-\\d{4}";  // در regex: \d{3}-\d{4}
```

</div>


## ۱.۲ آناتومی یک regex برای اعتبارسنجی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Pattern.compile("^[a-z]{3}\\d{2}$")
//              ^  ^^^  ^^^  ^
//              |   |    |   └── پایان رشته
//              |   |    └────── دقیقاً ۲ رقم
//              |   └─────────── دقیقاً ۳ حرف کوچک
//              └─────────────── شروع رشته
```

</div>


---

# 📝 تمرین‌های جلسه ۱

برای هر کدوم، **کد جاوای کامل** بنویس (کلاس با `main`). سعی کن اول خودت، بعد جواب.

### تمرین ۱
رشته‌ای رو اعتبارسنجی کن که **فقط شامل حروف کوچک انگلیسی** باشه (`a-z`)، حداقل ۱ کاراکتر.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"abc"    → true
"Abc"    → false
"abc1"   → false
""       → false
```

</div>


### تمرین ۲
کدی بنویس که چک کنه رشته **دقیقاً ۸ رقم** باشه (کد ملی ساده‌شده).

### تمرین ۳
شماره موبایل ایران: با `09` شروع بشه و بعدش **۹ رقم** (جمعاً ۱۱ رقم).

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"09123456789"  → true
"0912345678"   → false (۱۰ رقم)
"9123456789"   → false (با 9 شروع نشده)
```

</div>


### تمرین ۴
یک کد پستی: **دقیقاً ۱۰ رقم**، ولی می‌تونه بین رقم‌ها `-` داشته باشه (مثلاً `12345-6789`). یعنی `-` اختیاریه.

### تمرین ۵
نام کاربری: **بین ۳ تا ۱۶ کاراکتر**، فقط حروف انگلیسی بزرگ/کوچک، رقم، و `_`.

---

## 💡 راهنما (اگه گیر کردی)

- `\d` = یک رقم، `\d{8}` = دقیقاً ۸ رقم
- `[a-z]` = یک حرف کوچک، `[a-zA-Z0-9_]` = همه‌چیز مجاز
- `{3,16}` = بین ۳ تا ۱۶
- `-?` = صفر یا یک `-`

---

کدهای جوابت رو بفرست (حتی اگه ناقص یا اشتباه باشه — اشتباه بهترین جاست برای یاد گرفتن!). من بررسی می‌کنم، اشکالات رو می‌گم، و بعد می‌ریم جلسه ۲ که **کلاس‌های کاراکتری و کوانتیفایرها رو عمیق‌تر** کار می‌کنیم.

آماده‌ای؟ 🚀
</div>



<!-- SOURCE: 1.md -->
# File: 1.md

# File: /pragraming/javaCore/RegularExpression/1.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

عالی بود! 👏 کدت کامپایل می‌شه و ساختار درستیه. الان دقیق بررسی می‌کنیم — **۳ تا از ۵ تا درسته، ۲ تا مشکل داره، و چند نکته سبک هم هست.**

---

## ✅ چی درست بود

| تمرین | الگو | وضعیت |
|-------|------|-------|
| ۱ | `^[a-z]+$` | ✅ درست |
| ۲ | `^\d{8}$` | ✅ درست |
| ۳ | `^[0][9]\d{9}$` | ✅ درست (ولی می‌شد تمیزتر) |

## ❌ تمرین ۴ — مشکل جدی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String postalCode = "^[0-9-]{10}$";
```

</div>


این الگو یعنی: **«دقیقاً ۱۰ کاراکتر از مجموعهٔ {رقم، خط تیره}»**. یعنی `-` رو به عنوان کاراکتر مجاز داخل `[]` گذاشتی — پس هر ترکیبی از ۱۰ تا رقم/دش قبول می‌شه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"----------"   → ✅ true  ❌ (فقط دش!)
"1-2-3-4-56"   → ✅ true  ❌ (چند دش پشت هم)
"-123456789"   → ✅ true  ❌ (شروع با دش)
```

</div>


### چرا؟

`[0-9-]` یعنی **یکی از این کاراکترها: ۰ تا ۹ یا `-`**. این «اختیاری بودن `-`» نیست — یعنی دش خودش یکی از گزینه‌های مجازه.

اختیاری کردن باید **بیرون** از `[]` و با `?` انجام بشه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ۵ رقم، خط تیرهٔ اختیاری، ۵ رقم = ۱۰ رقم + دش اختیاری بین‌شون
String postalCode = "^\\d{5}-?\\d{5}$";
```

</div>


**نکته:** توی صورت تمرین یه ناسازگاری کوچیک بود — گفتم «۱۰ رقم» ولی مثال `12345-6789` فقط ۹ رقمه. با الگوی بالا این‌ها قبول می‌شن:
- `1234567890` ✅
- `12345-67890` ✅
- `12345-6789` ❌ (۹ رقمه)

## ❌ تمرین ۵ — `$` فراموش شده

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String user = "^[A-Za-z0-9_]{3,16}";   // ← $ نداره
```

</div>


اینجا **شانسی کار می‌کنه**، چون `matches()` خودش کل رشته رو چک می‌کنه. ولی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Pattern.compile("^[A-Za-z0-9_]{3,16}").matcher("ali123_ali_with_extra").find();
// true ❌ چون فقط پیشوند رو match کرده
```

</div>


یعنی اگه یه روز از `find()` استفاده کنی، این باگ می‌شه. **همیشه `$` رو بذار.**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String user = "^[A-Za-z0-9_]{3,16}$";
```

</div>


---

## 💡 نکات سبک (خوبه بدونی، ضروری نیست)

**۱. `[0][9]` عجیبه — بنویس `09` یا `0[9]`:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String iranMobile = "^09\\d{9}$";   // ساده‌تر و خواناتر
```

</div>


**۲. `[A-Za-z0-9_]` همون `\w` هست** (در جاوا پیش‌فرض ASCII):

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String user = "^\\w{3,16}$";
```

</div>


⚠️ ولی حواست باشه: اگه بعداً پرچم `Pattern.UNICODE_CHARACTER_CLASS` رو فعال کنی، `\w` حروف فارسی و ... رو هم شامل می‌شه. برای اعتبارسنجی سختگیرانه ASCII، `[A-Za-z0-9_]` امن‌تره.

**۳. `^...$` با `matches()` تکراریه ولی ضرر نداره.** من خودم همیشه می‌ذارم، چون:
- خوندن کد رو شفاف می‌کنه (قصدت «کل رشته» است)
- اگه یه روز به `find()` سوییچ کردی، امن می‌مونی

---

## 🔧 نسخهٔ نهایی همهٔ ۵ تمرین

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
public class Validators {
    public static void main(String[] args) {
        // ۱
        String lowChar = "^[a-z]+$";
        System.out.println("adc".matches(lowChar));           // true

        // ۲
        String nationalCode = "^\\d{8}$";
        System.out.println("12345678".matches(nationalCode)); // true

        // ۳
        String iranMobile = "^09\\d{9}$";
        System.out.println("09123456789".matches(iranMobile));// true

        // ۴
        String postalCode = "^\\d{5}-?\\d{5}$";
        System.out.println("1234567890".matches(postalCode)); // true
        System.out.println("12345-67890".matches(postalCode));// true
        System.out.println("----------".matches(postalCode)); // false ✅

        // ۵
        String user = "^[A-Za-z0-9_]{3,16}$";
        System.out.println("ali123_ali".matches(user));       // true
        System.out.println("ab".matches(user));               // false
        System.out.println("a".repeat(17).matches(user));     // false
    }
}
```

</div>


---

## 🎯 دو تمرین بونوس (کوتاه، قبل از جلسه ۲)

### بونوس ۱
شماره تلفن ثابت تهران: با `021` شروع بشه، بعدش **دقیقاً ۸ رقم**، و کاربر ممکنه با یا بدون خط تیره بنویسه:
- `02112345678` ✅
- `021-12345678` ✅
- `0211234567` ❌ (۷ رقم)

### بونوس ۲
بفهم **چرا** این الگو همه‌چیز رو قبول می‌کنه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String bad = "^\\d*$";
System.out.println("".matches(bad));       // ?
System.out.println("12345".matches(bad));  // ?
```

</div>


بعد بگو چطور می‌شه کاری کرد که **حداقل ۱ رقم** الزامی باشه.

---

## 📅 پیش‌نمایش جلسه ۲

توی جلسهٔ بعد می‌ریم سراغ:

1. **کوانتیفایرها** به طور کامل: `* + ? {n} {n,m}` و حالت‌های **greedy / lazy / possessive**
2. **کلاس‌های کاراکتری** حرفه‌ای: `\d \w \s` و منفی‌هاشون `\D \W \S`، و تفاوت `[abc]` با `(abc)`
3. **داکرمنت‌های واقعی اعتبارسنجی:** ایمیل، کد ملی ۱۰ رقمی با چک‌سام، شبا، کد پستی واقعی ایران
4. **تله‌های رایج** مثل همون `[0-9-]` که امروز خوردی — چند تا هم از این جنس

جواب بونوس‌ها رو بفرست تا بریم جلسه ۲. 🚀
</div>



<!-- SOURCE: 2.1.md -->
# File: 2.1.md

# File: /pragraming/javaCore/RegularExpression/2.1.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# معنی `\\` در `"[a\\-z]"`

## دو مرحله‌ی جدا

رشته‌ی `"[a\\-z]"` در جاوا اول توسط **کامپایلر جاوا** پردازش می‌شود، بعد توسط **موتور regex**. پس باید دو لایه را از هم جدا کرد:

| لایه | چیزی که می‌بیند | نتیجه |
|---|---|---|
| رشته‌ی جاوا | `[a\\-z]` | `\\` → یک بک‌اسلش `\` |
| رشته‌ی واقعی (ورودی regex) | `[a\-z]` | `\-` → خط تیره‌ی literal |
| معنای regex | یک کلاس کاراکتر شامل `a`، `-`، `z` | |

## `\\` در جاوا چیست؟

در رشته‌های جاوا، بک‌اسلش یک کاراکتر escape است. برای اینکه یک بک‌اسلش **واقعی** در رشته قرار بگیرد، باید دوتا بنویسید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"\\"        // رشته‌ای با یک کاراکتر: \
"\n"        // رشته‌ای با یک کاراکتر: newline
"\-"        // ❌ خطای کامپایل: \- یک escape معتبر جاوا نیست
```

</div>


پس `\\` صرفاً یعنی «یک بک‌اسلش به موتور regex بده».

## `\-` در regex چه معنایی دارد؟

داخل کلاس کاراکتر `[...]`، خط تیره `-` معمولاً **بازه** می‌سازد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```regex
[a-z]   → هر حرف کوچک از a تا z
[0-9]   → هر رقم
```

</div>


اگر بخواهید خود کاراکتر `-` را هم داخل کلاس داشته باشید، باید آن را escape کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```regex
[a\-z]  → دقیقاً یکی از سه کاراکتر: a ، - ، z
```

</div>


پس `[a\-z]` یعنی «a یا خط تیره یا z» — نه بازه.

> نکته: می‌توانستید `\-` را در جاوا به‌صورت `"[-az]"` هم بنویسید (خط تیره در ابتدا یا انتهای کلاس بازه نمی‌سازد). اما استفاده از `\\-` صریح‌تر است و بعضی سبک‌ها آن را ترجیح می‌دهند.

## جدول معادل‌ها

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"[a\\-z]"   // regex: [a\-z]   → a یا - یا z
"[a-z]"     // regex: [a-z]    → بازه‌ی a تا z
"[a\\-z]" == "[a\\-z]"
```

</div>


اگر کنجکاوید ببینید regex واقعی چیست:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
System.out.println("[a\\-z]");   // چاپ می‌کند: [a\-z]
```

</div>


## چرا در کد قبلی `\\` زیاد دیدید؟

در همان کد ادغام Markdown، الگوهایی مثل:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"(<img\\b[^>]*?\\bsrc\\s*=\\s*)([\"'])([^\"']+)\\2"
```

</div>


هر `\\b`، `\\s`، `\\2` در واقع `\b`، `\s`، `\2` به موتور regex هستند. اگر `"\b"` می‌نوشتید، جاوا آن را «backspace» تفسیر می‌کرد و regex خراب می‌شد. به همین دلیل برای هر بک‌اسلشِ regex باید `\\` بنویسید.

### جمع‌بندی

- `\\` = escape جاوا برای تولید یک `\` واقعی
- `\-` = escape regex برای اینکه `-` به‌عنوان کاراکتر literal در نظر گرفته شود، نه عملگر بازه
- `[a\-z]` = مجموعه‌ی {a, -, z}
</div>



<!-- SOURCE: 2.2.md -->
# File: 2.2.md

# File: /pragraming/javaCore/RegularExpression/2.2.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# regex کد ملی ایران (فقط قالب)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```regex
^(?!000)[0-9]{10}$
```

</div>


## در جاوا

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
private static final Pattern IR_NATIONAL_CODE =
        Pattern.compile("^(?!000)[0-9]{10}$");

public static boolean isValidNationalCodeFormat(String code) {
    return code != null && IR_NATIONAL_CODE.matcher(code).matches();
}
```

</div>


اگر بخواهید از `\d` استفاده کنید، در جاوا باید دوبار بک‌اسلش بنویسید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?!000)\\d{10}$"
```

</div>


اما `[0-9]` مطمئن‌تر است، چون `\d` در بعضی تنظیمات یونیکد ارقام غیرلاتین را هم می‌پذیرد.

## توضیح اجزا

| جزء | معنی |
|---|---|
| `^` | ابتدای رشته |
| `(?!000)` | lookahead منفی: سه کاراکتر بعدی نباید دقیقاً `000` باشند |
| `[0-9]{10}` | دقیقاً ۱۰ رقم ASCII |
| `$` | انتهای رشته |

## مثال

| ورودی | نتیجه |
|---|---|
| `0012345678` | ✅ معتبر (سه رقم اول `001` است) |
| `1234567890` | ✅ معتبر |
| `0001234567` | ❌ نامعتبر (سه رقم اول `000`) |
| `0000000000` | ❌ نامعتبر |
| `123456789` | ❌ نامعتبر (۹ رقم) |
| `12345678901` | ❌ نامعتبر (۱۱ رقم) |
| `12345abcde` | ❌ نامعتبر (حرف دارد) |

## نکته مهم

این regex فقط **قالب** را بررسی می‌کند. کد ملی ایران یک **رقم کنترل** هم دارد (الگوریتم وزن‌دار). اگر اعتبارسنجی واقعی می‌خواهید، بعد از عبور از regex باید checksum را هم چک کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
public static boolean isValidIranianNationalCode(String code) {
    if (code == null || !code.matches("^(?!000)[0-9]{10}$")) return false;

    int check = Character.getNumericValue(code.charAt(9));
    int sum = 0;
    for (int i = 0; i < 9; i++) {
        sum += Character.getNumericValue(code.charAt(i)) * (10 - i);
    }
    int r = sum % 11;
    return (r < 2 && check == r) || (r >= 2 && check == 11 - r);
}
```

</div>


اگر فقط همان دو شرطی که گفتید کافی است، همان regex بالا پاسخ کامل است.
</div>



<!-- SOURCE: 2.3.md -->
# File: 2.3.md

# File: /pragraming/javaCore/RegularExpression/2.3.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# اشکالات الگوی `^.+@.+\..+$`

این الگو **فقط یک ظاهر ساده** را چک می‌کند و خیلی چیزهای نامعتبر را می‌پذیرد. مهم‌ترین اشکالات:

## ۱. چند `@` را قبول می‌کند

`.+` حریص (greedy) است و محدودیتی روی `@` ندارد. پس این‌ها **match** می‌شوند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
a@b@c.d      ✅ (ولی نامعتبر است)
user@@x.com  ✅ (ولی نامعتبر است)
@a.b         ✅ (local part خالی)
a@.b         ✅ (دامنه با نقطه شروع می‌شود)
```

</div>


دلیل: `^.+` می‌تواند تا آخرین `@` را ببلعد و بعد backtrack کند.

## ۲. فاصله و کاراکترهای ممنوع را قبول می‌کند

`"."` در regex هر کاراکتری جز newline است — از جمله **فاصله**:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"a b@c d.e f"   ✅ match می‌شود (کاملاً نامعتبر)
"a\tb@c.d"      ✅
"a\"b@c.d"      ✅
```

</div>


کاراکترهای مجاز در local part (طبق RFC 5322) فقط این‌ها هستند:
`a-z A-Z 0-9 ! # $ % & ' * + - / = ? ^ _ ` { | } ~ .`
و کاراکترهایی مثل `"`, `(`, `)`, `,`, `:`, `;`, `<`, `>`, `@`, `[`, `\`, `]`, فاصله و کنترلی‌ها **ممنوع** هستند.

## ۳. نقطه‌های پشت‌سرهم و ابتدا/انتها را قبول می‌کند

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"a..b@c.d"     ✅ (دو نقطه پشت‌سرهم در local part)
".a@c.d"       ✅ (local با نقطه شروع)
"a.@c.d"       ✅ (local با نقطه تمام)
"a@b..c"       ✅ (دامنه با .. )
"a@b.c."       ✅ (دامنه با نقطه تمام)
```

</div>


## ۴. TLD را بی‌قید می‌پذیرد

`\..+$` هر چیزی بعد از آخرین نقطه را قبول می‌کند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"a@b.c"        ✅ (TLD یک‌حرفی)
"a@b.1"        ✅ (TLD عددی)
"a@b.-x"       ✅
"a@b.c d"      ✅ (TLD با فاصله!)
```

</div>


TLD معتبر: حداقل دو حرف alphabetic.

## ۵. محدودیت طول ندارد

RFC 5321 می‌گوید local part حداکثر ۶۴ و کل آدرس حداکثر ۲۵۴ کاراکتر است. `.+` این‌ها را چک نمی‌کند.

## ۶. `$` در جاوا فقط «انتهای رشته» نیست

در جاوا `$` قبل از newline پایانی هم match می‌شود. اگر از `find()` استفاده کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Pattern.compile("^.+@.+\\..+$").matcher("a@b.c\nX").find()  // true!
```

</div>


اگر می‌خواهید مطمئن شوید کل رشته مصرف شده، از `\z` استفاده کنید یا از `matches()` که خودش کل رشته را anchor می‌کند.

## ۷. `String` به‌جای `Pattern`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String email = "^.+@.+\\..+$";   // ❌ فقط رشته
```

</div>


اگر در حلقه استفاده شود، هر بار دوباره کامپایل می‌شود. بهتر است `static final Pattern` باشد.

---

## نسخه‌ی بهتر (هنوز کامل نیست، ولی خیلی امن‌تر)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
private static final Pattern EMAIL = Pattern.compile(
    "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+" +
    "(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*" +   // dot-atom
    "@" +
    "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+" + // labels
    "[A-Za-z]{2,63}\\z"                            // TLD
);
```

</div>


این نسخه:
- فقط یک `@` می‌پذیرد
- نقطه‌ی پشت‌سرهم / ابتدا / انتها را رد می‌کند
- هر label دامنه را ۱ تا ۶۳ کاراکتر و بدون `-` در ابتدا/انتها چک می‌کند
- TLD را حداقل ۲ حرف alphabetic می‌خواهد
- با `\z` مطمئن می‌شود کل رشته مصرف شده

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
public static boolean isValidEmail(String s) {
    return s != null && s.length() <= 254 && EMAIL.matcher(s).matches();
}
```

</div>


## نکته‌ی مهم

**هیچ regex‌ای نمی‌تواند ایمیل را ۱۰۰٪ معتبرسنجی کند** — RFC 5322 کامل خیلی پیچیده است (quoted strings، comments، IP literals، …). رویکرد رایج و توصیه‌شده:

1. یک regex **محافظه‌کارانه** مثل بالا برای رد کردن ورودی‌های بدیهی
2. **تأیید واقعی** با ارسال ایمیل (verification link)
3. (اختیاری) DNS/MX lookup روی دامنه

اگر فقط می‌خواهید جلوی `"a@b"` و `"asdf"` را بگیرید، همان نسخه‌ی بالا کافی است.
</div>



<!-- SOURCE: 2.md -->
# File: 2.md

# File: /pragraming/javaCore/RegularExpression/2.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">



# 🎓 جلسه ۲ — کوانتیفایرها و کلاس‌های کاراکتری (عمیق)

این جلسه **قلب اعتبارسنجی**‌ه. اگه این رو کامل بفهمی، ۸۰٪ اعتبارسنجی‌ها رو راحت می‌نویسی.

## ۲.۱ کوانتیفایرها — لیست کامل

| کوانتیفایر | معنی | مثال | match می‌شه با |
|-----------|------|------|---------------|
| `?` | ۰ یا ۱ | `colou?r` | `color`, `colour` |
| `*` | ۰ یا بیشتر | `ab*` | `a`, `ab`, `abb`, `abbb` |
| `+` | ۱ یا بیشتر | `ab+` | `ab`, `abb` (نه `a`) |
| `{n}` | دقیقاً n | `\d{3}` | `123` (نه `12`, نه `1234`) |
| `{n,}` | حداقل n | `\d{3,}` | `123`, `1234`, `12345` |
| `{n,m}` | بین n تا m | `\d{3,5}` | `123`, `1234`, `12345` |

## ۲.۲ سه حالت کوانتیفایر — Greedy / Lazy / Possessive

این بخشی‌ه که خیلی‌ها نمی‌دونن و بعداً باگ می‌سازه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String text = "<a><b><c>";
```

</div>


| الگو | نتیجه | توضیح |
|------|-------|-------|
| `<.+>` (greedy) | `<a><b><c>` | بیشترین مقدار ممکن |
| `<.+?>` (lazy) | `<a>`, `<b>`, `<c>` | کمترین مقدار ممکن |
| `<.++>` (possessive) | `<a><b><c>` (بدون backtracking) | مثل greedy ولی بدون عقب‌گرد |

**پیش‌فرض `greedy` هست.** برای اعتبارسنجی معمولاً همین خوبه. ولی برای **استخراج** (مثلاً از HTML یا لاگ) معمولاً `lazy` (`?`) می‌خوای.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// مثال واقعی: استخراج محتوای تگ <b>
String html = "<b>سلام</b> و <b>خداحافظ</b>";
Pattern.compile("<b>(.*?)</b>");   // lazy → دو تا match جدا
Pattern.compile("<b>(.*)</b>");    // greedy → یک match بزرگ
```

</div>


## ۲.۳ کلاس‌های کاراکتری — لیست کامل

| نماد | معنی | معادل |
|------|------|-------|
| `\d` | یک رقم | `[0-9]` |
| `\D` | غیر رقم | `[^0-9]` |
| `\w` | word (حرف/رقم/_ ) | `[a-zA-Z0-9_]` (پیش‌فرض ASCII) |
| `\W` | غیر word | `[^a-zA-Z0-9_]` |
| `\s` | فضای خالی (space, tab, \n...) | `[ \t\n\x0B\f\r]` |
| `\S` | غیر فضای خالی | — |
| `.` | **هر** کاراکتری به‌جز newline | — |

## ۲.۴ ⚠️ تله‌های رایج (این‌ها رو حفظ کن)

**تله ۱: `.` با `matches()` و رشتهٔ خالی**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"".matches(".*");   // true ✅ (صفر کاراکتر)
"".matches(".+");   // false ✅ (حداقل یک کاراکتر)
```

</div>


**تله ۲: `.` شامل newline نمی‌شه**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"a\nb".matches("a.b");   // false ❌
"a\nb".matches("a(?s).b"); // true (یا با Pattern.DOTALL)
```

</div>


**تله ۳: `-` داخل `[]`**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"[a-z]"    // بازه: هر حرف کوچک ✅
"[az-]"    // حرف a، حرف z، یا دش (چون آخر `[]` هست)
"[-az]"    // همون بالا (چون اول `[]` هست)
"[a\\-z]"  // حرف a، دش، حرف z (escape شده)
```

</div>

دش در **وسط** `[]` معنی «بازه» می‌ده. این دقیقاً همون چیزیه که توی تمرین ۴ جلسهٔ قبل خوردی.

**تله ۴: `^` داخل `[]` معنی نگاتیو داره**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"[abc]"    // a یا b یا c
"[^abc]"   // هر چیزی به‌جز a, b, c (حداقل یک کاراکتر)
```

</div>


**تله ۵: `\w` حروف فارسی رو نمی‌گیره (پیش‌فرض)**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"سلام".matches("\\w+");   // false ❌
```

</div>

اگه لازم داری Unicode هم پشتیبانی بشه، `Pattern.UNICODE_CHARACTER_CLASS` یا `\p{L}` لازمه (جلسهٔ ۳).

## ۲.۵ نکته‌ای که خیلی کمک می‌کنه: «چی مجاز نیست؟» رو بپرس

برای اعتبارسنجی، دو طرز فکر:

**الف) «چه چیزایی مجازه»** (whitelist — پیشنهادی):

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^[a-z]+$"   // فقط حروف کوچک
```

</div>


**ب) «چه چیزایی مجاز نیست»** (blacklist — خطرناک):

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^[^0-9]+$"  // هر چیزی به‌جز رقم ← شامل فاصله، ایموجی، ...
```

</div>


همیشه از **الف** استفاده کن. blacklist نشت داره.

---

## 📝 تمرین‌های جلسه ۲ (۶ تا — سخت‌تر از قبل)

برای هرکدوم **الگو + یه تست کوچیک** بنویس.

### تمرین ۱ — کوانتیفایر `*` و `+` (مفهومی، ولی بنویس)
این‌ها true هستن یا false؟ چرا؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"".matches("a*")          // ?
"".matches("a+")          // ?
"aaa".matches("a{2,}")    // ?
"aa".matches("a{2,}")     // ?
"a".matches("a{2,}")      // ?
"abcdef".matches("a.*f")  // ?
"af".matches("a.*f")      // ?
```

</div>


### تمرین ۲ — کد ملی ۱۰ رقمی واقعی
کد ملی ایران: **دقیقاً ۱۰ رقم**. سه رقم اول **نباید همه صفر باشن** (مثل `0001234567` نامعتبره).

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"1234567890"  → true
"0001234567"  → false
"123456789"   → false (۹ رقم)
"12345678901" → false (۱۱ رقم)
```

</div>


**راهنما:** از lookahead منفی استفاده کن: `(?!...)` — در جلسهٔ ۳ مفصل می‌گم ولی توی این یه مورد می‌تونی امتحان کنی. یا از یه روش دیگه هم می‌شه (بدون lookahead) — هر دو درسته.

### تمرین ۳ — کد ملی «با چک‌سام» (چالشی)
فقط با Regex **نمی‌شه** چک‌سام کد ملی رو حساب کرد. پس:
1. اول Regex بنویس که فقط ۱۰ رقم و سه رقم اول غیرصفر رو قبول کنه
2. بعد یه متد جاوا بنویس که چک‌سام واقعی رو چک کنه (الگوریتم معروف: مجموع رقم‌ها × وزن، mod 11)

این تمرین بهت یاد می‌ده **مرز Regex کجاست** — بخش مهمی از اعتبارسنجی درست.

### تمرین ۴ — ایمیل (نسخهٔ کاربردی، نه استاندارد کامل)
ایمیل: `username@domain.tld`
- username: حروف انگلیسی، رقم، `.`، `_`، `-` (حداقل ۱ کاراکتر)
- `@`
- domain: حروف، رقم، `-` (حداقل ۱ کاراکتر)
- `.`
- tld: حروف (حداقل ۲ کاراکتر)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"ali@gmail.com"        → true
"ali.2000@test.co.uk"  → true
"ali@"                 → false
"@gmail.com"           → false
"ali@gmail"            → false (tld نداره)
```

</div>


### تمرین ۵ — این الگو چه اشکالی داره؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String email = "^.+@.+\\..+$";
```

</div>

چرا این برای اعتبارسنجی **بد** هست؟ حداقل ۲ تا مشکل بگو. (نکته: از بحث blacklist vs whitelist کمک بگیر.)

### تمرین ۶ — URL ساده
URL که با `http://` یا `https://` شروع می‌شه، بعد domain (حروف/رقم/`-`/`.`، حداقل ۱ کاراکتر)، و اختیاراً یه `/path` با هر کاراکتری به‌جز فاصله.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"https://google.com"           → true
"http://test.org/path/to/page" → true
"ftp://google.com"             → false
"google.com"                   → false
```

</div>


---

## 💡 راهنماها

| چی می‌خوای | چطور |
|-----------|------|
| دقیقاً ۱۰ رقم | `\d{10}` |
| سه رقم اول غیر از ۰۰۰ | `(?!000)` یا `[1-9]\d{2}` برای بخش اول + `\d{7}` |
| حروف+رقم+بعضی نمادها | `[A-Za-z0-9._-]` |
| اختیاری | `?` |
| `(?!...)` = «از اینجا به بعد نباید شروع بشه با...» | جلسهٔ ۳ کامل می‌گم |
| tld حداقل ۲ حرف | `[a-zA-Z]{2,}` |

---

هر ۶ تا رو بنویس. **مخصوصاً تمرین ۵ رو جدی بگیر** — این طرز فکر (چرا این الگو بد است؟) از هر تکنیک Regex مهم‌تره.

بعد جلسه ۳ می‌ریم **lookahead/lookbehind** که برای اعتبارسنجی حرفه‌ای حیاتیه. 🚀
</div>



<!-- SOURCE: 3.md -->
# File: 3.md

# File: /pragraming/javaCore/RegularExpression/3.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# 🎓 جلسه ۳ — Lookarounds و پرچم‌ها (قلب اعتبارسنجی حرفه‌ای)

قبل از شروع، **جواب‌های سریع جلسهٔ ۲** رو بذارم که یه‌جا جمع‌بندی بشه (اگه هنوز تمرین‌ها رو نفرستادی، اول خودت تلاش کن، بعد بیا):

<details>
<summary>📋 کلید سریع جلسهٔ ۲ (کلیک کن)</summary>

**تمرین ۱:** `true`، `false`، `true`، `true`، `false`، `true`، `true`

**تمرین ۲:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?!000)\\d{10}$"                          // با lookahead
"^(?:[1-9]\\d{2}|0[1-9]\\d|00[1-9])\\d{7}$" // بدون lookahead
```

</div>


**تمرین ۴:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^[A-Za-z0-9._-]+@[A-Za-z0-9-]+\\.[A-Za-z]{2,}$"
```

</div>


**تمرین ۵:** `^.+@.+\\..+$` ← `.+` هرچیزی به‌جز newline رو قبول می‌کنه (blacklist)، پس `a b c@x.y z` هم قبول می‌شه. راه‌حل: whitelist با `[A-Za-z0-9._-]`.

**تمرین ۶:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^https?://[A-Za-z0-9.-]+(/\\S*)?$"
```

</div>


</details>

الان بریم جلسهٔ ۳. این جلسه شاید **مهم‌ترین جلسهٔ کل دوره** باشه.

---

## ۳.۱ Lookaround چیه؟

تا حالا هرچی خوندیم **کاراکتر مصرف می‌کرد** (یعنی قسمتی از رشته رو match می‌کرد). Lookaround ها **صفر کاراکتر مصرف می‌کنن** — فقط **نگاه می‌کنن** که چیزی هست یا نیست، ولی از روش رد نمی‌شن. به همین دلیل بهشون **zero-width assertion** (ادعای صفر-عرض) هم می‌گن.

چهار نوع داریم:

| نحو        | اسم                 | معنی                                      |
|------------|---------------------|-------------------------------------------|
| `(?=...)`  | Positive Lookahead  | «از اینجا به بعد باید با `...` شروع بشه»  |
| `(?!...)`  | Negative Lookahead  | «از اینجا به بعد نباید با `...` شروع بشه» |
| `(?<=...)` | Positive Lookbehind | «از اینجا به قبل باید `...` باشه»         |
| `(?<!...)` | Negative Lookbehind | «از اینجا به قبل نباید `...` باشه»        |

**Lookahead به راست نگاه می‌کنه، Lookbehind به چپ.** تفاوت `=` (positive) و `!` (negative) هم همون «هست/نیست» هست.

---

## ۳.۲ Positive Lookahead — `(?=...)`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// رقمی که بعدش «تومان» اومده باشه
Pattern.compile("\\d+(?= تومان)").matcher("5000 تومان");
// match: "5000" (بدون مصرف کردن " تومان")
```

</div>


توجه کن: **فقط `5000` match می‌شه**، نه `5000 تومان`. چون `(?=...)` خودش صفر کاراکتره.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// اعتبارسنجی: رمز باید حداقل یه رقم داشته باشه (بدون اینکه بگیم کجا)
"^(?=.*\\d).+$"
```

</div>


## ۳.۳ Negative Lookahead — `(?!...)`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ایمیل که با admin شروع نشه
"^(?!admin)[A-Za-z0-9._-]+@[A-Za-z0-9-]+\\.[A-Za-z]{2,}$"
```

</div>

`(?!admin)` یعنی: «سه‌چهار کاراکتر بعدی «admin» نباشه».

**همین الگو رو توی تمرین ۲ جلسهٔ ۲ استفاده کردیم:** `^(?!000)\d{10}$` یعنی «۱۰ رقم، ولی سه رقم اولش ۰۰۰ نباشه».

## ۳.۴ Positive Lookbehind — `(?<=...)`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// رقمی که قبلش $ اومده
Pattern.compile("(?<=\\$)\\d+").matcher("$100 and $200");
// match می‌کنه: 100 و 200 (بدون $)
```

</div>


## ۳.۵ Negative Lookbehind — `(?<!...)`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// رقمی که قبلش $ نیومده
Pattern.compile("(?<!\\$)\\d+").matcher("$100 and 200");
// match می‌کنه: 200 (چون 100 قبلش $ داره)
```

</div>


---

## ۳.۶ ⚠️ محدودیت مهم جاوا در Lookbehind

**در جاوا (برخلاف بعضی زبان‌ها)، Lookbehind باید طول محدود داشته باشه.** یعنی نمی‌تونی `+` یا `*` داخل `(?<=...)` بذاری:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ❌ این کامپایل می‌شه ولی موقع اجرا throw می‌کنه:
Pattern.compile("(?<=\\d+)abc");

// ✅ باید بازهٔ محدود بدی:
Pattern.compile("(?<=\\d{1,10})abc");

// ✅ بدون کوانتیفایر هم درسته:
Pattern.compile("(?<=\\$)\\d+");
```

</div>


**قانون طلایی:** داخل `(?<=...)` فقط `{n}` یا `{n,m}` (با m مشخص) مجازه، نه `*` و `+` و `{n,}`.

⚠️ این محدودیت فقط روی **Lookbehind** هست. **Lookahead مشکلی نداره** و می‌تونی `+` و `*` آزادانه بذاری.

---

## ۳.۷ الگوهای اعتبارسنجی واقعی با Lookahead

این‌ها رو **حفظ کن** — در ۹۰٪ پروژه‌ها لازمت می‌شن:

### رمز عبور قوی (بین ۸ تا ۲۰، حداقل یه رقم، یه حرف کوچک، یه حرف بزرگ، یه کاراکتر خاص)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,20}$"
```

</div>


**چرا اینطوری؟** هر `(?=...)` از **ابتدای رشته** نگاه می‌کنه (`.*` یعنی «هرچیزی بین»)، بدون اینکه مصرف کنه. بعد آخرش `.{8,20}` کل رشته رو match می‌کنه.

این تکنیک رو «**Lookahead chain**» یا «زنجیرهٔ lookahead» می‌گن — قدرتمندترین الگوی اعتبارسنجی چندشرطی.

### کد ملی (۱۰ رقم، ۳ رقم اول غیر از ۰۰۰)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?!000)\\d{10}$"
```

</div>


### شبا (شماره شبا ایران: `IR` + ۲۴ رقم)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^IR\\d{24}$"
```

</div>


### کد پستی ایران (۱۰ رقم، بدون صفر ابتدایی، حداکثر ۵ رقم تکراری)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?!0)(?!.*(\\d)\\1{4})\\d{10}$"
```

</div>

`(?!.*(\\d)\\1{4})` یعنی: «از اینجا به بعد (تا آخر رشته) هیچ رقم چهارباری تکرار نشده باشه». `\\1` = backreference به گروه اول.

### نام کاربری که با عدد شروع نشه

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?![0-9])[A-Za-z0-9_]{3,16}$"
```

</div>


### پسورد بدون فاصله و بدون کاراکترهای خاص خطرناک

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?!.*[<>\"'])[\\x20-\\x7E]{8,20}$"   // فقط کاراکترهای چاپ‌شدنی ASCII به‌جز <>\"'
```

</div>


---

## ۳.۸ پرچم‌ها (Flags)

Flag ها رفتار کلی Pattern رو تغییر می‌دن. یا موقع کامپایل می‌دی، یا **inline** داخل regex:

| Flag                      | Inline | کار                                              |
|---------------------------|--------|--------------------------------------------------|
| `CASE_INSENSITIVE`        | `(?i)` | حساس نبودن به بزرگی/کوچکی                        |
| `MULTILINE`               | `(?m)` | `^` و `$` به ابتدا/انتهای **هر خط** (نه کل رشته) |
| `DOTALL`                  | `(?s)` | `.` با newline هم match می‌شه                    |
| `UNICODE_CASE`            | `(?u)` | `(?i)` روی Unicode هم اعمال بشه                  |
| `UNICODE_CHARACTER_CLASS` | `(?U)` | `\d` و `\w` و `\s` Unicode-aware بشن             |
| `COMMENTS`                | `(?x)` | فضای خالی نادیده گرفته بشه، `#` کامنت بشه        |

### نمونه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// inline
"^(?i)abc$"      // ABC, abc, AbC, ... همه ok

// با Pattern
Pattern.compile("^abc$", Pattern.CASE_INSENSITIVE);

// ترکیب
Pattern.compile("^abc$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

// inline ترکیبی
"^(?im)^abc$"    // case-insensitive + multiline
```

</div>


### `UNICODE_CHARACTER_CLASS` — نکتهٔ حیاتی برای فارسی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// پیش‌فرض: \w فقط ASCII
"سلام".matches("\\w+");   // false ❌

// با (?U) یا Pattern.UNICODE_CHARACTER_CLASS
Pattern.compile("\\w+", Pattern.UNICODE_CHARACTER_CLASS)
       .matcher("سلام").matches();  // true ✅

// یا inline:
"سلام".matches("(?U)\\w+");  // true ✅
```

</div>


---

## ۳.۹ Unicode Properties — `\p{...}`

برای کار با فارسی و زبان‌های غیرانگلیسی، `\p{...}` فوق‌العاده‌ست:

| الگو           | معنی                              |
|----------------|-----------------------------------|
| `\p{L}`        | هر حرف (هر زبانی)                 |
| `\p{Lu}`       | حرف بزرگ                          |
| `\p{Ll}`       | حرف کوچک                          |
| `\p{N}`        | هر رقم (هر زبانی، شامل ۰-۹ فارسی) |
| `\p{Nd}`       | رقم اعشاری                        |
| `\p{P}`        | نقطه‌گذاری                        |
| `\p{IsArabic}` | اسکریپت عربی (فارسی هم داخلش)     |
| `\p{IsLatin}`  | اسکریپت لاتین                     |

### کاربرد عملی برای اعتبارسنجی نام فارسی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// فقط حروف فارسی/عربی (بدون اعداد و علائم)
"^[\\p{IsArabic}\\s]{2,50}$"

// یا با بازهٔ کد پوینت (کنترل دقیق‌تر)
"^[\\u0600-\\u06FF\\s]{2,50}$"
```

</div>


### پسوندهای حرف خاص فارسی:

اگه می‌خوای فقط حروف رایج فارسی رو بپذیری (پ، چ، ژ، گ و ...):

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^[آ-ی\\s]{2,50}$"
```

</div>

بازهٔ `آ-ی` (U+0622 تا U+06CC) تقریباً همهٔ حروف رایج فارسی رو شامل می‌شه.

---

## 📝 تمرین‌های جلسه ۳ (۷ تا)

### تمرین ۱ — رمز عبور متوسط
رمز: بین ۸ تا ۲۰ کاراکتر، **حداقل یه حرف** و **حداقل یه رقم**.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"abc12345"    → true
"abcdefgh"    → false (رقم نداره)
"12345678"    → false (حرف نداره)
"abc123"      → false (کوتاه)
```

</div>


### تمرین ۲ — نام کاربری که با رقم شروع نشه
بین ۳ تا ۱۶ کاراکتر، حروف/رقم/`_`، **اولی نباید رقم باشه**.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"ali123"   → true
"123ali"   → false
"a_b"      → true
"ab"       → false (کوتاه)
```

</div>


### تمرین ۳ — پسورد با تمام شرط‌ها
بین ۱۰ تا ۲۵ کاراکتر، **حداقل**:
- یه حرف کوچک
- یه حرف بزرگ
- یه رقم
- یه کاراکتر از `@#$%!`

### تمرین ۴ — اعتبارسنجی با Lookbehind
یک pattern بنویس که فقط **اعدادی که بعد از `$` اومدن** رو استخراج کنه.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String text = "قیمت: $100 و مالیات: $20 و تخفیف: 5";
// چی استخراج می‌شه؟ فقط 100 و 20
```

</div>


### تمرین ۵ — این الگو چرا کار نمی‌کنه؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String pwd = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Z]+$";
```

</div>

(توضیح: کاربر انتظار داره پسورد حداقل یه حرف کوچک داشته باشه، ولی همچین چیزی هیچ‌وقت match نمی‌شه. چرا؟)

### تمرین ۶ — ایمیل دقیق‌تر با Lookaround
ایمیل استاندارد، ولی:
- نقطه **نباید** اول یا آخر username باشه
- username نمی‌تونه دو نقطهٔ پشت‌سرهم داشته باشه (`ali..reza` نامعتبر)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"ali.reza@gmail.com"  → true
".ali@gmail.com"      → false
"ali.@gmail.com"      → false
"ali..reza@gmail.com" → false
```

</div>


**راهنما:** از lookahead استفاده کن: `(?![.])` و `(?!.*\\.\\.)`.

### تمرین ۷ — پیچیده: اعتبارسنجی تاریخ میلادی
تاریخ `YYYY-MM-DD`، ولی فقط خیلی ساده:
- سال: ۴ رقم از ۱۹۰۰ تا ۲۰۹۹
- ماه: ۰۱ تا ۱۲
- روز: ۰۱ تا ۳۱

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"2024-03-15" → true
"2024-13-01" → false (ماه ۱۳)
"2024-03-32" → false (روز ۳۲)
"1899-01-01" → false (سال قبل ۱۹۰۰)
```

</div>


**راهنما:** `(?:19|20)\d{2}` برای سال. برای ماه و روز از `(?:0[1-9]|1[0-2])` و `(?:0[1-9]|[12]\d|3[01])` استفاده کن.

---

## 💡 راهنمای سريع

| می‌خوای...                    | بنویس          |
|-------------------------------|----------------|
| حداقل یه رقم **جایی** در رشته | `^(?=.*\d)`    |
| حداقل یه حرف بزرگ **جایی**    | `^(?=.*[A-Z])` |
| رشته با X شروع نشه            | `^(?!X)`       |
| رشته شامل Y نباشه             | `^(?!.*Y)`     |
| اعداد بعد از `$`              | `(?<=\$)\d+`   |
| اعداد قبل از `$`              | `\d+(?=\$)`    |
| کاراکتر تکراری ۳ بار          | `(.)\1{2}`     |

---

## 📅 پیش‌نمایش جلسهٔ ۴

- **گروه‌های نام‌دار** `(?<year>\d{4})` و `Matcher.group("year")`
- **`appendReplacement` / `appendTail`** برای replace پیچیده
- **Backreference ها** `\1` `\2`
- **Atomic groups** `(?>...)` و **possessive quantifiers** `*+` `++` `?+`
- **Catastrophic backtracking** — چرا بعضی regex ها سرور رو می‌کشن 💀
- **Performance**: `Pattern` رو کش کن، از `String.matches` داخل حلقه بپرهیز

---

تمرین‌ها رو بفرست. **مخصوصاً ۳، ۶، ۷ رو جدی بگیر** — این‌ها ترکیب همهٔ چیزهاییه که تا حالا یاد گرفتی. 🚀
</div>



<!-- SOURCE: 4q.md -->
# File: 4q.md

# File: /pragraming/javaCore/RegularExpression/4q.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# 🎓 جلسه ۴ — گروه‌ها، Backreference ها و Performance

> ⚠️ **توجه:** تمرین‌های جلسهٔ ۳ رو نفرستادی. اگه دوست داری، بعد از این جلسه بفرست — ولی برای اینکه عقب نیفتی، بریم جلسهٔ ۴. اگه جایی از جلسهٔ ۳ گیج شدی، بگو تا برگردیم.

این جلسه دو تا موضوع داره که **کاملاً متفاوت** به نظر می‌رسن ولی در واقع به هم وصلن:
1. **گروه‌ها** — برای استخراج و جایگزینی هوشمند
2. **Performance و backtracking** — چرا بعضی regex ها سرور رو می‌کشن 💀

---

## ۴.۱ گروه‌های شماره‌دار — یادآوری سریع

هر `(...)` یه گروه می‌سازه که از ۱ شماره‌گذاری می‌شه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Pattern p = Pattern.compile("(\\d{4})-(\\d{2})-(\\d{2})");
Matcher m = p.matcher("2024-03-15");
if (m.matches()) {
    System.out.println(m.group(1));  // 2024
    System.out.println(m.group(2));  // 03
    System.out.println(m.group(3));  // 15
    System.out.println(m.group(0));  // 2024-03-15 ← کل match
}
```

</div>


## ۴.۲ گروه‌های نام‌دار — `(?<name>...)`

وقتی گروه‌ها زیاد می‌شن، شماره‌ها گیج‌کننده می‌شن. **گروه نام‌دار** بخونایی کد رو نجات می‌ده:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String regex = "(?<year>\\d{4})-(?<month>\\d{2})-(?<day>\\d{2})";
Matcher m = Pattern.compile(regex).matcher("2024-03-15");
if (m.matches()) {
    System.out.println(m.group("year"));   // 2024
    System.out.println(m.group("month"));  // 03
    System.out.println(m.group("day"));    // 15
}
```

</div>


### ⚠️ نکتهٔ حیاتی: فقط حروف و رقم، بدون خط تیره

نام گروه باید با **حرف** شروع بشه و فقط `[A-Za-z0-9]` داشته باشه. `(?<my-name>...)` **کار نمی‌کنه**، `(?<myName>...)` درسته.

### پسوند جاوا (اختصاصی): `(?<name>...)` = `(?<name>...)`

جاوا یه نحو جایگزین هم داره که استاندارد نیست:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"(?<year>\\d{4})"   // استاندارد
"(?'year'\\d{4})"   // فقط در بعضی زبان‌ها، در جاوا هم کار می‌کنه ولی توصیه نمی‌شه
```

</div>


فقط از `(?<name>...)` استفاده کن.

### گروه بدون شمارش — `(?:...)`

اگه فقط برای گروه‌بندی می‌خوای گروه بسازی و نمی‌خوای به شمارش اضافه بشه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// می‌خوای "cat" یا "dog" رو گروه‌بندی کنی ولی شماره‌گذاری رو به‌هم نزنی
"^(?:cat|dog)s?$"   
// match: cat, cats, dog, dogs — بدون گروه اضافی
```

</div>


تفاوت:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"(cat|dog)"    // گروه ۱ = cat یا dog
"(?:cat|dog)"  // گروه‌بندی ولی بدون شماره
```

</div>


### گروه اتمیک — `(?>...)` (جلسهٔ بعد بیشتر ولی اینجا فقط معرفی)

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"(?>abc)"   // گروه اتمیک — بدون backtracking داخل گروه
```

</div>


---

## ۴.۳ Backreference ها — `\1`, `\2`, `\k<name>`

**Backreference یعنی «دقیقاً همون چیزی که قبلاً match شده»** — نه یک الگوی مشابه، بلکه خودِ همون متن.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// تشخیص حرف تکراری پشت‌سرهم: aa, bb, ... ولی نه ab
"(.)\\1"       // هر کاراکتری، بعد همون کاراکتر دوباره

// سه‌بار تکرار: aaa, bbb
"(.)\\1{2}"

// چهار رقم تکراری (مثل 0000 یا 1111)
"(\\d)\\1{3}"
```

</div>


### کاربرد در اعتبارسنجی واقعی: کد پستی بدون ۴ رقم تکراری پشت‌سرهم

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?!.*(\\d)\\1{3})\\d{10}$"
```

</div>

این می‌گه: «۱۰ رقم، به شرطی که هیچ‌جا ۴ رقم تکراری پشت‌سرهم نباشه»:
- `1234567890` ✅
- `1000012345` ❌ (چهار صفر پشت‌سرهم)

### Backreference به گروه نام‌دار: `\k<name>`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// match: "abcabc" ولی نه "abcdef"
"(?<word>[a-z]+)\\k<word>"
```

</div>


### ⚠️ تلهٔ کلاسیک: Backreference در Java باید escape بشه

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"(.)\\1"        // درست (backslash دو تا)
"(.)\1"         // غلط! کامپایل می‌شه ولی معنی octal escape می‌ده
```

</div>


### Backreference در Replacement: `$1`, `$2`, `${name}`

اینجا جای دیگه‌ای از regex-land هستیم — **در `replaceAll` و `appendReplacement`**:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// جابجایی اسم و فامیل
"ali rezaei".replaceAll("(\\w+)\\s+(\\w+)", "$2, $1");
// نتیجه: "rezaei, ali"

// با گروه نام‌دار
"2024-03-15".replaceAll(
    "(?<y>\\d{4})-(?<m>\\d{2})-(?<d>\\d{2})",
    "${d}/${m}/${y}"
);
// نتیجه: "15/03/2024"
```

</div>


⚠️ بین `$1` و `${name}` فرق هست: `$1` **در جاوا** همیشه باید با `${...}` یا `$N` و بعدش کاراکتر غیر رقم نوشته بشه، وگرنه `$12` رو «گروه ۱۲» می‌خونه نه «گروه ۱ + ۲». پس:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"abc".replaceAll("(\\w)", "$10");    // خطا یا رفتار عجیب
"abc".replaceAll("(\\w)", "${1}0");  // درست: "a0b0c0"
```

</div>


---

## ۴.۴ `appendReplacement` و `appendTail` — جایگزینی هوشمند

`replaceAll` ساده‌ست، ولی وقتی می‌خوای **روی هر match محاسبه انجام بدی**، این دو متد لازم می‌شن:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// مثال: هر عدد رو دو برابر کن
String input = "قیمت ۱۰۰ و ۲۰۰ و ۳۰۰";
Pattern p = Pattern.compile("\\d+");
Matcher m = p.matcher(input);
StringBuilder sb = new StringBuilder();

while (m.find()) {
    int doubled = Integer.parseInt(m.group()) * 2;
    m.appendReplacement(sb, String.valueOf(doubled));
}
m.appendTail(sb);

System.out.println(sb);  // قیمت ۲۰۰ و ۴۰۰ و ۶۰۰
```

</div>


### چرا این بهتر از `replaceAll` هست؟
- `replaceAll` فقط یه string replacement قبول می‌کنه
- `appendReplacement` اجازه می‌ده **مقدار رو از `Matcher` استخراج و محاسبه کنی**

### ⚠️ تله: `$` و `\` در replacement

داخل replacement، `$` و `\` کاراکتر خاصن. اگه می‌خوای عیناً چاپ بشن، باید escape بشن:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
m.appendReplacement(sb, "\\$" + m.group());  // دش $ قبلش
```

</div>


یا بهتر:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
m.appendReplacement(sb, Matcher.quoteReplacement("$" + m.group()));
```

</div>


**قانون:** همیشه وقتی مقدارت ممکنه `$` یا `\` داشته باشه، از `Matcher.quoteReplacement(...)` استفاده کن.

---

## ۴.۵ سه نوع کوانتیفایر — Greedy / Lazy / Possessive

دوباره یادآوری، ولی این بار می‌خوام **تفاوت عملی** شون رو نشون بدم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String s = "<a><b>";

// Greedy (پیش‌فرض) → بیشترین
"<.+>".matcher       → match: "<a><b>"

// Lazy → کمترین
"<.+?>".matcher      → match: "<a>"، بعد "<b>"

// Possessive → مثل greedy ولی بدون عقب‌گرد
"<.++>".matcher      → match: "<a><b>" (بدون backtracking، سریع‌تر)
```

</div>


**تفاوت Greedy و Possessive کجا معلوم می‌شه؟**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// هدف: <a>abc</a>
"<.+>".matches("<a>abc</a>")    // ✅ true (greedy، backtrack می‌کنه)
"<.++>".matches("<a>abc</a>")   // ❌ false (possessive، اول همه رو می‌خوره، بعد عقب نمی‌ره)
```

</div>


پس **possessive می‌تونه منجر به شکست بشه** که greedy موفق می‌شد. ولی به قیمت **سرعت خیلی بیشتر و امنیت در برابر backtracking**.

**قانون انتخاب:**
- برای اعتبارسنجی ساده (کل رشته = الگو): هر سه کار می‌کنن
- برای extraction: معمولاً lazy
- برای performance-critical با رشتهٔ طولانی: possessive اگه امکانش هست
- برای جلوگیری از catastrophic backtracking: possessive یا atomic

---

## ۴.۶ 💀 Catastrophic Backtracking — چرا بعضی regex ها سرور رو می‌کشن

این بخش رو **جدی بگیر**. این یه حملهٔ واقعی (ReDoS) هست که سایت‌های بزرگ رو down کرده.

### الگوی خطرناک:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(a+)+$".matches("aaaaaaaaaaaaaaaaaaaaaaaaaaaaX")
```

</div>


این چه کار می‌کنه؟
- `a+` اولین بار همه رو می‌خوره → به X می‌رسه → شکست
- backtrack: یه `a` رو پس می‌ده، `a+` دوم رو امتحان می‌کنه → شکست
- **یعنی برای n تا `a`، حدود 2^n حالت امتحان می‌شه**

برای ۳۰ تا `a`، ۱ میلیارد حالت. برای ۴۰ تا، سرور می‌مره. **این یه حملهٔ DoS کاملاً واقعیه.**

### چرا؟

**کوانتیفایر تودرتو** با همون کاراکتر: `(a+)+` یا `(a*)*` یا `(\d+)+` روی رشته‌ای که match نمی‌شه.

### سه راه‌حل:

**۱. Possessive:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(a++)+$"   // سریع، بدون backtracking
```

</div>


**۲. Atomic group:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?>a+)+$"  // همون کار
```

</div>


**۳. بازنویسی الگو** (بهترین راه):

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^a+$"       // این اصلاً کوانتیفایر تودرتو نداره!
```

</div>


### مثال واقعی از اعتبارسنجی ایمیل:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// 💀 خطرناک
"^([a-zA-Z0-9]+)*@..."       // (X+)* = فاجعه

// ✅ امن
"^[a-zA-Z0-9]+@..."
```

</div>


**قانون طلایی:** هیچ‌وقت `(X+)+` یا `(X*)*` ننویس. اگه یه `+` یا `*` داخل گروهه و بیرون گروه هم `+` یا `*` هست، ۹۹٪ باگه.

### پسورد قوی — چرا امن هست؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,20}$"
```

</div>


چرا این catastrophe نمی‌شه؟
- `.{8,20}` محدوده (نه `*` بی‌نهایت)
- `(?=.*...)` ها هم‌پوشانی ندارن (هر کدوم مستقل از هم نگاه می‌کنن)
- طول رشته محدوده

⚠️ ولی این **خطرناک** هست:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(.*[a-z].*[A-Z].*\\d.*)$"   // می‌تونه روی رشتهٔ طولانی کند شه
```

</div>


### ابزار تست: **regex101.com** یا **regexr.com**

هر دو یه بخش «debugger» دارن که می‌گن چند تا step انجام شده. اگه روی یه ورودی بد عدد انفجاری دیدی، الگو مشکل داره.

---

## ۴.۷ Performance در جاوا — ۵ قاعدهٔ طلایی

### قاعده ۱: `Pattern` رو **یک بار** کامپایل کن و کش کن

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ❌ بد — داخل حلقه Pattern هر بار کامپایل می‌شه
for (String s : list) {
    if (s.matches("^\\d+$")) { ... }   // کُنده!
}

// ✅ خوب — یک بار کامپایل
private static final Pattern PHONE = Pattern.compile("^09\\d{9}$");
for (String s : list) {
    if (PHONE.matcher(s).matches()) { ... }
}
```

</div>


`String.matches()` همون `Pattern.compile().matcher().matches()` هست، **هر بار** کامپایل می‌کنه. برای اعتبارسنجی در حلقه یا endpoint، **همیشه** `Pattern` استاتیک.

### قاعده ۲: `Pattern` immutable و thread-safe است — بذار `static final`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
public class Validators {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^09\\d{9}$");
    
    public static boolean isEmail(String s) { return EMAIL.matcher(s).matches(); }
    public static boolean isPhone(String s) { return PHONE.matcher(s).matches(); }
}
```

</div>


`Matcher` **thread-safe نیست** — پس `Matcher` رو local بساز، `Pattern` رو static بذار.

### قاعده ۳: از `find()` استفاده کن نه `matches()` وقتی دنبال زیررشته‌ای

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ❌ بد
"^.*\\d+.*$".matcher("abc123").matches()

// ✅ خوب
"\\d+".matcher("abc123").find()
```

</div>

دومی هم سریع‌تره هم خواناتر.

### قاعده ۴: از `^` و `$` وقتی `matches()` استفاده می‌کنی می‌تونی صرف‌نظر کنی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"\\d{8}".matcher("12345678").matches()   // true
"^\\d{8}$".matcher("12345678").matches() // true — ولی ~۵٪ کندتر (کم، ولی در حلقه مهم)
```

</div>


البته من **همیشه** پیشنهاد می‌کنم `^$` بذار — خوانایی مهم‌تره از ۵٪ micro-optimization، مگه اینکه bottleneck واقعی باشه.

### قاعده ۵: `Pattern.LITERAL` برای رشته‌های literal

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// وقتی کاربر ورودی می‌ده که "regex نیست" — مثلاً جستجوی ساده
Pattern.compile(Pattern.quote(userInput))   // امن
Pattern.compile(userInput, Pattern.LITERAL) // حتی بهتر
```

</div>

وگرنه اگه کاربر `.*` تایپ کنه، همه‌چیز رو match می‌کنه — **یه باگ امنیتی**.

---

## ۴.۸ 📌 چیت‌شیت نهایی جلسه

| چی می‌خوای | نحو |
|-----------|-----|
| گروه شماره‌دار | `(...)` → `$1` یا `group(1)` |
| گروه نام‌دار | `(?<name>...)` → `${name}` یا `group("name")` |
| گروه بدون شمارش | `(?:...)` |
| گروه اتمیک (بدون backtracking) | `(?>...)` |
| Backreference در الگو | `\1`، `\k<name>` |
| Backreference در replacement | `$1`، `${name}` |
| Possessive quantifier | `*+`، `++`، `?+`، `{n,m}+` |
| escape رشتهٔ replacement | `Matcher.quoteReplacement(s)` |
| escape رشته در regex | `Pattern.quote(s)` |

---

## 📝 تمرین‌های جلسه ۴ (۷ تا)

### تمرین ۱ — گروه‌های نام‌دار
یه الگو برای `YYYY-MM-DD` با گروه‌های نام‌دار بنویس. از ورودی تاریخ بگیر و چاپ کن: `روز: 15، ماه: 03، سال: 2024`.

### تمرین ۲ — Backreference
الگویی بنویس که کلمات **تکراری پشت‌سرهم** رو تشخیص بده:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
"hello hello world"       → match: "hello hello"
"the the cat and and dog" → match: "the the" و "and and"
```

</div>

**راهنما:** `\b(\w+)\s+\1\b`

### تمرین ۳ — جایگزینی با `$N`
ورودی: `"ali rezaei"` → خروجی: `"rezaei, ali"`. با `replaceAll` و گروه‌ها.

### تمرین ۴ — `appendReplacement` واقعی
یه رشته با اعداد: `"قیمت 5000 و 3000"`. هر عدد رو با `قیمت اصلی + ۱۰٪ مالیات` جایگزین کن.
خروجی: `"قیمت 5500 و 3300"`

### تمرین ۵ — 💀 آیا این الگو خطرناکه؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(\\d+)*$"
```

</div>

اگه بله، چرا؟ با چه ورودی‌ای مشکل می‌شه؟ چطور **دقیقاً** درستش می‌کنی؟

### تمرین ۶ — Refactor برای performance
این کد رو بازنویسی کن:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
public boolean isValidPhone(String s) {
    if (s == null) return false;
    for (int i = 0; i < 1000; i++) {
        if (s.matches("^09\\d{9}$")) return true;
    }
    return false;
}
```

</div>

حداقل ۲ مشکل رو حل کن.

### تمرین ۷ — چالش: کد ملی کامل
یه کلاس `NationalCodeValidator` بنویس با:
- `public static boolean isValidFormat(String code)` → regex-based: ۱۰ رقم، ۳ رقم اول غیر از ۰۰۰
- `public static boolean isValid(String code)` → علاوه بر format، **چک‌سام** رو هم حساب کن (الگوریتم: هر رقم × وزن نزولی ۱۰ تا ۲، جمع، mod 11، مقایسه با رقم آخر — اگه mod == 10 یا mod+رقم آخر == 11، معتبره)
- Test کن با `"1234567890"` و `"0001234567"` و چندتا معتبر/نامعتبر.

این تمرین بهت یاد می‌ده **مرز regex کجاست** — بعضی چیزها اصلاً نباید با regex حل بشن.

---

## 💡 راهنمای سریع

| می‌خوای... | بنویس |
|-----------|-------|
| گروه نام‌دار | `(?<y>\d{4})` |
| بدون گروه‌بندی (فقط ترکیب) | `(?:...)` |
| همون چیزِ قبلی | `\1` |
| امن در replacement | `Matcher.quoteReplacement(...)` |
| امن در الگو (ورودی کاربر) | `Pattern.quote(...)` |
| Possessive | `++`, `*+`, `?+` |
| الگوی امن `(X+)+` | `X+` (ساده‌اش کن!) |

---

## 📅 پیش‌نمایش جلسهٔ ۵ (آخری)

- **Refactor کامل** یه کلاس اعتبارسنجی از صفر
- **Validators واقعی** برای: ایمیل استاندارد، موبایل، کد ملی، شبا، کد پستی، تاریخ شمسی، نام فارسی
- **Unit testing** regex ها در JUnit
- **الگوهای ضدالگو (anti-patterns)** رایج در codebase ها
- **ابزارها:** regex101، Debuggex، IntelliJ regex checker
- یه **پروژهٔ کوچیک** کامل

---

تمرین‌ها رو بفرست! **مخصوصاً ۵، ۶، ۷ رو جدی بگیر.** 🚀
</div>



<!-- SOURCE: 5q.md -->
# File: 5q.md

# File: /pragraming/javaCore/RegularExpression/5q.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# 🎓 جلسه ۵ — کارگاه نهایی: از تئوری به کد واقعی

> ⚠️ **توجه:** تمرین‌های جلسهٔ ۲، ۳ و ۴ رو نفرستادی. این جلسه **آخرین جلسهٔ دوره** است و یه **پروژهٔ کامل** می‌سازیم. اگه بعدش تمرین‌ها رو بفرستی، بررسی می‌کنم. ولی این جلسه رو از دست نده — این جلسه همه‌چیز رو به هم وصل می‌کنه.

---

## ۵.۱ چرا این جلسه مهم‌ترین جلسه‌ست؟

تا الان تکه‌تکه یاد گرفتی: کوانتیفایر، lookaround، گروه، backreference، performance. ولی **اعتبارسنجی واقعی** این‌ها رو با هم ترکیب می‌کنه و چندتا چیز دیگه هم اضافه می‌کنه:

- ✅ **Null safety** — `matches()` روی `null` NPE می‌ده
- ✅ **Trim** — کاربر `" ali "` می‌فرسته یا `"ali"`؟
- ✅ **Unicode** — فارسی، عربی، ایموجی
- ✅ **Normalization** — ارقام فارسی `۰۱۲` vs لاتین `012`
- ✅ **Timeout** — جلوگیری از ReDoS
- ✅ **Testing** — بدون unit test، regex = باگ خفته

---

## ۵.۲ کلاس `Validators` نهایی (production-ready)

این کلاس رو **کپی کن**، تست کن، استفاده کن. همه چیزهایی که یاد گرفتی اینجاست:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
import java.util.regex.Pattern;

public final class Validators {

    private Validators() {}  // utility class

    // ═══════════════════════════════════════════════
    // الگوها — همه static final
    // ═══════════════════════════════════════════════

    // ایمیل کاربردی (نه RFC کامل، ولی ۹۹٪ موارد واقعی)
    private static final Pattern EMAIL = Pattern.compile(
        "^[A-Za-z0-9](?:[A-Za-z0-9._-]{0,62}[A-Za-z0-9])?@" +
        "[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?" +
        "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$"
    );

    // موبایل ایران
    private static final Pattern MOBILE_IR = Pattern.compile("^09\\d{9}$");

    // تلفن ثابت ایران (با کد شهر، ساده‌شده)
    private static final Pattern PHONE_IR = Pattern.compile("^0\\d{2,3}-?\\d{7,8}$");

    // کد ملی — فقط format، چک‌سام جدا
    private static final Pattern NATIONAL_CODE_FORMAT =
        Pattern.compile("^(?!000)\\d{10}$");

    // کد پستی ایران: ۱۰ رقم، بدون صفر اول، بدون ۵ رقم تکراری پشت‌سرهم
    private static final Pattern POSTAL_CODE_IR = Pattern.compile(
        "^(?!0)(?!.*(\\d)\\1{4})\\d{10}$"
    );

    // شبا: IR + ۲۴ رقم
    private static final Pattern SHEBA = Pattern.compile("^IR\\d{24}$");

    // تاریخ شمسی YYYY/MM/DD یا YYYY-MM-DD
    // سال ۱۳۰۰-۱۴۹۹، ماه ۰۱-۱۲، روز ۰۱-۳۱ (بدون دقت کامل تقویم)
    private static final Pattern JALALI_DATE = Pattern.compile(
        "^1[34]\\d{2}[-/]" +
        "(?:0[1-9]|1[0-2])[-/]" +
        "(?:0[1-9]|[12]\\d|3[01])$"
    );

    // نام فارسی: حداقل ۲ کاراکتر، فقط حروف فارسی + فاصله + ZWNJ (نیم‌فاصله)
    private static final Pattern PERSIAN_NAME = Pattern.compile(
        "^[\\u0600-\\u06FF\\u200c\\s]{2,50}$"
    );

    // رمز قوی: ۱۰-۲۵، حداقل یک حرف کوچک، یک حرف بزرگ، یک رقم، یک کاراکتر خاص
    private static final Pattern STRONG_PASSWORD = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%!&*])[A-Za-z\\d@#$%!&*]{10,25}$"
    );

    // URL ساده http/https
    private static final Pattern URL = Pattern.compile(
        "^https?://[A-Za-z0-9.-]+(?::\\d{1,5})?(?:/\\S*)?$"
    );

    // ═══════════════════════════════════════════════
    // متدهای public
    // ═══════════════════════════════════════════════

    public static boolean isEmail(String s) {
        return matches(EMAIL, s);
    }

    public static boolean isMobileIR(String s) {
        return matches(MOBILE_IR, s);
    }

    public static boolean isPhoneIR(String s) {
        return matches(PHONE_IR, s);
    }

    public static boolean isPostalCodeIR(String s) {
        return matches(POSTAL_CODE_IR, s);
    }

    public static boolean isSheba(String s) {
        return matches(SHEBA, s);
    }

    public static boolean isJalaliDate(String s) {
        return matches(JALALI_DATE, s);
    }

    public static boolean isPersianName(String s) {
        return matches(PERSIAN_NAME, s);
    }

    public static boolean isStrongPassword(String s) {
        return matches(STRONG_PASSWORD, s);
    }

    public static boolean isUrl(String s) {
        return matches(URL, s);
    }

    /**
     * کد ملی: format + چک‌سام
     */
    public static boolean isNationalCode(String s) {
        if (!matches(NATIONAL_CODE_FORMAT, s)) return false;
        return hasValidNationalCodeChecksum(s);
    }

    // ═══════════════════════════════════════════════
    // helpers
    // ═══════════════════════════════════════════════

    private static boolean matches(Pattern p, String s) {
        return s != null && p.matcher(s).matches();
    }

    /**
     * الگوریتم چک‌سام کد ملی ایران.
     * جمع (رقم[i] × (10-i)) برای i=0..8، mod 11.
     * اگه mod >= 2 و mod != رقم آخر → invalid.
     * اگه mod == 0 یا mod == 1 و رقم آخر == mod → valid.
     */
    private static boolean hasValidNationalCodeChecksum(String code) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            sum += (code.charAt(i) - '0') * (10 - i);
        }
        int r = sum % 11;
        int last = code.charAt(9) - '0';
        return (r < 2 && last == r) || (r >= 2 && last == 11 - r);
    }
}
```

</div>


### نکات کلیدی این کلاس

**۱. `s != null` قبل از `matcher`:** بدون این، `null` → NPE. هر validator حرفه‌ای اینو چک می‌کنه.

**۲. `private constructor`:** utility class نباید نمونه‌سازی بشه.

**۳. همه Pattern ها `static final`:** یک بار کامپایل، thread-safe.

**۴. regex جدا از logic:** چک‌سام کد ملی در متد جدا. **regex نباید همه‌کاره باشه**.

**۵. ایمیل واقعی:** `[A-Za-z0-9](?:[...]{0,62}[A-Za-z0-9])?` اجازه نمی‌ده نقطه اول/آخر باشه و از `..` پشت‌سرهم جلوگیری می‌کنه (تمرین ۶ جلسهٔ ۳ — بالاخره جواب!).

---

## ۵.۳ نکات پنهان که هیچ دوره‌ای بهت نمی‌گه

### ۱. ارقام فارسی — دشمن خاموش اعتبارسنجی

کاربر ایرانی ممکنه `۰۹۱۲۳۴۵۶۷۸۹` بفرسته، نه `09123456789`. اگه مستقیم `\d` بذاری، **fail می‌شه**. راه‌حل: **نرمال‌سازی قبل از اعتبارسنجی**.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
public static String normalizeDigits(String s) {
    if (s == null) return null;
    StringBuilder sb = new StringBuilder(s.length());
    for (char c : s.toCharArray()) {
        if (c >= '\u06F0' && c <= '\u06F9') {        // ارقام فارسی ۰-۹
            sb.append((char) ('0' + (c - '\u06F0')));
        } else if (c >= '\u0660' && c <= '\u0669') { // ارقام عربی ٠-٩
            sb.append((char) ('0' + (c - '\u0660')));
        } else {
            sb.append(c);
        }
    }
    return sb.toString();
}
```

</div>


حالا:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
public static boolean isMobileIR(String s) {
    return matches(MOBILE_IR, normalizeDigits(s));
}
```

</div>


### ۲. Trim — کاربر همیشه فاصله می‌فرسته

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
private static boolean matches(Pattern p, String s) {
    return s != null && p.matcher(s.strip()).matches();  // strip() ← نه trim()
}
```

</div>


⚠️ `trim()` فقط ASCII فاصله رو حذف می‌کنه؛ `strip()` Unicode-aware هست (NBSP، ZWNJ و ... رو هم می‌گیره). **همیشه `strip()`** — مگه در Java < 11 باشی.

### ۳. Unicode Normalization — قاتل خاموش فارسی

`"سلام"` و `"سَلام"` و `"سـلام"` ممکنه در برخی سیستم‌ها **بایت‌های متفاوت** داشته باشن. برای مقایسه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
import java.text.Normalizer;

String normalized = Normalizer.normalize(input, Normalizer.Form.NFC);
```

</div>


⚠️ ولی برای اعتبارسنجی **سختگیرانه** (که فقط حروف مجازن)، معمولاً NFC کافیه. برای ذخیره/مقایسه، **همیشه NFC**.

### ۴. ZWNJ (نیم‌فاصله) — `\u200c`

`"می‌روم"` vs `"میروم"` — دومی غلطه ولی کاربر ممکنه بفرسته. ZWNJ کاراکتر `U+200C` هست. توی `PERSIAN_NAME` با `\u200c` پشتیبانی می‌شه.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"می\u200cروم"   // با نیم‌فاصله
"میروم"         // بدون
```

</div>


### ۵. Timeout برای جلوگیری از ReDoS

حتی اگه الگوت امن باشه، **دشمن می‌تونه ورودی طراحی کنه**. اگه اعتبارسنجی روی endpoint public هست، timeout بذار:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
import java.util.concurrent.*;

public static boolean matchesSafe(Pattern p, String s, long timeoutMs) {
    if (s == null) return false;
    ExecutorService ex = Executors.newSingleThreadExecutor();
    try {
        Future<Boolean> f = ex.submit(() -> p.matcher(s.strip()).matches());
        return f.get(timeoutMs, TimeUnit.MILLISECONDS);
    } catch (TimeoutException e) {
        return false;  // ورودی مشکوک، رد کن
    } catch (Exception e) {
        return false;
    } finally {
        ex.shutdownNow();
    }
}
```

</div>


⚠️ این **thread pool جدید** می‌سازه — برای هر request گران هست. راه بهتر: **یک Executor مشترک** با thread محدود + صف، یا کتابخانه‌ای مثل **`com.google.re2j`** (regex خطی، بدون backtracking).

### ۶. زمان استفاده از **کتابخانه** نه Regex دستی

یه قانون طلایی: **اگه regex از ۸۰ کاراکتر گذشت، احتمالاً باید کتابخانه استفاده کنی.**

| کار | کتابخانه |
|-----|----------|
| ایمیل (RFC کامل) | `commons-validator` (Apache) — `EmailValidator` |
| URL | `java.net.URI` + `java.net.URL` — خود JDK |
| تاریخ شمسی | `java.time.chrono.HijrahDate` یا کتابخانه‌های `jalali` |
| اعتبارسنجی Bean | `jakarta.validation` + `@Pattern`, `@Email` |
| کد ملی / شبا | خودت بنویس (معمولاً منطق چک‌سام هست) |

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// به جای regex دستی:
try { new URI(input); return true; }
catch (URISyntaxException e) { return false; }
```

</div>


**اعتبارسنجی با URI و URL واقعاً درست‌تره چون استاندارد رو کامل پیاده کرده.**

---

## ۵.۴ Unit Testing — چرا و چطور

بدون تست، regex خفته می‌مونه. یه تست کوچیک برای هر validator:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ValidatorsTest {

    @Test
    void mobileIR_valid() {
        assertTrue(Validators.isMobileIR("09123456789"));
    }

    @Test
    void mobileIR_invalid() {
        assertFalse(Validators.isMobileIR(null));
        assertFalse(Validators.isMobileIR(""));
        assertFalse(Validators.isMobileIR("0912345678"));    // ۱۰ رقم
        assertFalse(Validators.isMobileIR("091234567890"));  // ۱۲ رقم
        assertFalse(Validators.isMobileIR("08123456789"));   // با 08
        assertFalse(Validators.isMobileIR("0912345678a"));   // حرف
    }

    @Test
    void nationalCode_valid() {
        assertTrue(Validators.isNationalCode("0499370899")); // کد معتبر واقعی
        assertTrue(Validators.isNationalCode("0790419904"));
    }

    @Test
    void nationalCode_invalidChecksum() {
        assertFalse(Validators.isNationalCode("1234567890")); // چک‌سام نامعتبر
        assertFalse(Validators.isNationalCode("0001234567")); // ۰۰۰ اول
    }

    @Test
    void passwordReDoS_safe() {
        // ورودی بد برای ReDoS — نباید بلاک بشه
        String evil = "a".repeat(50) + "X";
        long start = System.currentTimeMillis();
        Validators.isStrongPassword(evil);
        long elapsed = System.currentTimeMillis() - start;
        assertTrue(elapsed < 100, "احتمال catastrophic backtracking");
    }
}
```

</div>


### ✅ چه چیزهایی تست کنیم؟

- **positive:** ورودی‌های معتبر (حداقل ۳ تا، مختلف‌الجنس)
- **negative:** ورودی‌های نامعتبر (حداقل ۵ تا، هر حالت شکست)
- **edge:** خالی، null، فقط فاصله، طولانه، Unicode، ارقام فارسی
- **ReDoS:** ورودی طراحی‌شده، اجرا باید < 100ms بشه

### ⚠️ تست کد ملی

کدهای معتبر واقعی پیدا کن (گوشه و کنار اینترنت) و تست کن. **هیچ‌وقت به تست خودت اعتماد نکن بدون کد معتبر واقعی** — الگوریتم رو ممکنه اشتباه پیاده کنی و تست خودت هم تاییدش کنه.

---

## ۵.۵ Anti-pattern های واقعی (این‌ها رو در codebase ها می‌بینی)

### ❌ Anti-pattern ۱: `matches()` داخل حلقه/endpoint

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ❌ کامپایل در هر بار
if (input.matches("^\\d+$")) { ... }

// ✅
private static final Pattern DIGITS = Pattern.compile("^\\d+$");
if (DIGITS.matcher(input).matches()) { ... }
```

</div>


### ❌ Anti-pattern ۲: `^...$` با `find()`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// اگه find() می‌خوای، ^$ لازم نیست ولی ضرر هم نداره
"\\d+".matcher("abc123").find()   // ✅
```

</div>


### ❌ Anti-pattern ۳: بازه‌های خیلی بزرگ

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ❌ کند
"^[\\u0000-\\uFFFF]+$"

// ✅ مشخص کن چی مجازه
"^[A-Za-z0-9_]+$"
```

</div>


### ❌ Anti-pattern ۴: `.*` جایگزین `\w` یا `\d`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ❌ هرچیزی مجازه
"^.*@.*\\..*$"

// ✅
"^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
```

</div>


### ❌ Anti-pattern ۵: نبود `^$`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// ❌ فقط چک می‌کنه "شامل عدد هست"
"\\d+".matches("abc123def")   // true ❌
```

</div>


### ❌ Anti-pattern ۶: `(.*)*` یا `(a+)+` (ReDoS)

### ❌ Anti-pattern ۷: Regex برای HTML

**هرگز** HTML رو با regex پارس نکن. `Jsoup` یا `XML Parser` استفاده کن. regex برای HTML هم شکننده‌ست هم کند.

### ❌ Anti-pattern ۸: Regex بی‌نهایت طولانی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// اگه regex > ۸۰ کاراکتر شد، یا comment بذار یا بازش کن
```

</div>


---

## ۵.۶ 🔧 ابزارهایی که هر روز لازم داری

| ابزار | کاربرد |
|-------|--------|
| **regex101.com** | بهترین دیباگر regex — step-by-step، توضیح هر بخش، تست ReDoS |
| **regexr.com** | دیباگر زنده، با reference سریع |
| **debuggex.com** | نمودار بصری regex |
| **IntelliJ IDEA Regex Checker** | Alt+Enter روی regex → Check RegExp (فقط Ultimate) |
| **`jshell`** | تست سریع در ترمینال (JDK 9+) |

### jshell — تست سریع در ترمینال

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
$ jshell
jshell> "09123456789".matches("^09\\d{9}$")
$1 ==> true

jshell> Pattern.compile("^\\d+$").matcher("123").matches()
$2 ==> true
```

</div>


**عادت کن قبل از نوشتن کد در IntelliJ، اول در jshell یا regex101 تست کنی.**

---

## ۵.۷ 🎯 پروژهٔ نهایی — `FormValidator` کامل

یه کلاس `FormValidator` بنویس که یک **فرم ثبت‌نام** رو اعتبارسنجی کنه. سختگیرانه و با پیام خطای دقیق.

### ورودی: یه `Map<String, String>`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Map<String, String> form = new HashMap<>();
form.put("firstName", "علی");
form.put("lastName", "رضایی");
form.put("nationalCode", "0499370899");
form.put("mobile", "09123456789");
form.put("email", "ali.rezaei@gmail.com");
form.put("password", "Abc12345@x");
form.put("postalCode", "1234567890");
form.put("birthDate", "1370/05/22");
```

</div>


### خروجی: `List<String>` از پیام‌های خطا (خالی = معتبر)

### قواعد:

| فیلد | قاعده |
|------|-------|
| `firstName` / `lastName` | نام فارسی، ۲-۵۰ کاراکتر، حداقل ۲ کاراکتر غیرفاصله |
| `nationalCode` | کد ملی کامل (format + چک‌سام) |
| `mobile` | موبایل ایران |
| `email` | ایمیل |
| `password` | رمز قوی |
| `postalCode` | کد پستی ایران |
| `birthDate` | تاریخ شمسی، **سن بین ۱۸ تا ۱۰۰ سال** نسبت به امروز |

### چالش اضافه:

- ✅ همه ورودی‌ها رو `strip` و `normalizeDigits` کن
- ✅ اگه فیلد null یا خالی، پیام «فیلد X الزامی است»
- ✅ پیام خطا **دقیق** باشه، نه «مقدار نامعتبر»

### نمونهٔ خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ERROR] firstName: باید فقط شامل حروف فارسی باشد
[ERROR] birthDate: سن باید بین ۱۸ تا ۱۰۰ سال باشد
```

</div>


### راهنمای محاسبهٔ سن از تاریخ شمسی:

از `java.time.chrono.HijrahDate` استفاده نکن (تقویم هجری قمری متفاوته). ساده‌ترین راه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
// تبدیل ساده: سال شمسی حدوداً = سال میلادی - 621
int birthYear = Integer.parseInt(birthDate.substring(0, 4));
int currentJalaliYear = 1403;  // یا محاسبه کن
int age = currentJalaliYear - birthYear;
```

</div>


(توجه: این تقریبیه. برای دقت کامل، از کتابخانهٔ `jalali` یا `persian-date` استفاده کن — این خودش یه درس بزرگه: **مرز regex کجاست**.)

---

## ۵.۸ 📌 جواب تمرین‌های قبلی (همه یک‌جا)

بذار یه‌جا جواب همهٔ تمرین‌های ۲، ۳، ۴ رو بذارم تا اگه دوست داشتی مقایسه کنی:

<details>
<summary>🎯 جواب‌ها (کلیک)</summary>

**جلسهٔ ۲ — تمرین ۲ (کد ملی format):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?!000)\\d{10}$"
```

</div>


**جلسهٔ ۲ — تمرین ۴ (ایمیل):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^[A-Za-z0-9._-]+@[A-Za-z0-9-]+\\.[A-Za-z]{2,}$"
```

</div>


**جلسهٔ ۲ — تمرین ۶ (URL):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^https?://[A-Za-z0-9.-]+(/\\S*)?$"
```

</div>


**جلسهٔ ۳ — تمرین ۱ (رمز متوسط):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?=.*[A-Za-z])(?=.*\\d).{8,20}$"
```

</div>


**جلسهٔ ۳ — تمرین ۳ (رمز قوی):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%!]).{10,25}$"
```

</div>


**جلسهٔ ۳ — تمرین ۴ (اعداد بعد از $):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"(?<=\\$)\\d+"
// یا:
"\\$\\K\\d+"   // در جاوا \K کار نمی‌کنه، فقط PCRE
```

</div>


**جلسهٔ ۳ — تمرین ۵ (چرا کار نمی‌کنه):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Z]+$"
```

</div>

`[A-Z]+` فقط حرف بزرگ مجازه، ولی `(?=.*[a-z])` می‌خواد حرف کوچک هم باشه — تناقض. **هیچ‌وقت match نمی‌شه.** جواب درست:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]+$"
```

</div>


**جلسهٔ ۳ — تمرین ۶ (ایمیل بدون نقطهٔ اول/آخر و `..`):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?!.*\\.\\.)(?![.])[A-Za-z0-9._-]*[A-Za-z0-9](?:@)[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
```

</div>

یا ساده‌تر (نسخهٔ نهایی جلسهٔ ۵):

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^[A-Za-z0-9](?:[A-Za-z0-9._-]{0,62}[A-Za-z0-9])?@...$"
```

</div>


**جلسهٔ ۳ — تمرین ۷ (تاریخ میلادی):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(?:19|20)\\d{2}-(?:0[1-9]|1[0-2])-(?:0[1-9]|[12]\\d|3[01])$"
```

</div>


**جلسهٔ ۴ — تمرین ۲ (کلمات تکراری):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"\\b(\\w+)\\s+\\1\\b"
```

</div>


**جلسهٔ ۴ — تمرین ۳ (جابجایی اسم و فامیل):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"ali rezaei".replaceAll("(\\w+)\\s+(\\w+)", "$2, $1")
// → "rezaei, ali"
```

</div>


**جلسهٔ ۴ — تمرین ۵ (ReDoS):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"^(\\d+)*$"   // 💀 روی "123...X" انفجاری
// راه‌حل:
"^\\d+$"      // کوانتیفایر تودرتو حذف
// یا:
"^(?:\\d+)*$"  // (بهتر، ولی بازم امن نیست اگه ) بعد از * باشه)
// بهترین:
"^\\d*$"
```

</div>


**جلسهٔ ۴ — تمرین ۶ (performance):**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
private static final Pattern PHONE = Pattern.compile("^09\\d{9}$");
public boolean isValidPhone(String s) {
    if (s == null) return false;
    String normalized = normalizeDigits(s.strip());
    return PHONE.matcher(normalized).matches();  // خارج از حلقه
}
```

</div>


**جلسهٔ ۴ — تمرین ۷ (چک‌سام کد ملی):** ← همون `hasValidNationalCodeChecksum` جلسهٔ ۵.

</details>

---

## ۵.۹ 🎓 نقشهٔ راه بعد از دوره

تازه شروع کارته. چیزهایی که هنوز یاد نگرفتی:

### سطح بعدی Regex:
- **Conditional patterns:** `(?(1)yes|no)` — ولی جاوا پشتیبانی محدود داره
- **Recursive patterns** — برای پارس ساختارهای تودرتو (JSON و ...)
- **`\G`** — match پیوسته
- **`Pattern.asPredicate()`** — برای Stream API
- **`Pattern.splitAsStream()`** — برای split تنبل

### دنیای بزرگ‌تر:
- **`java.text.MessageFormat`** و `String.format` — جایگزین‌های بهتر برای خیلی کارها
- **Bean Validation (jakarta.validation):** `@Pattern`, `@Email`, `@Size` — استاندارد اعتبارسنجی در Spring
- **کتابخانه‌های اعتبارسنجی:** Apache Commons Validator، Hibernate Validator
- **`re2j`** — Regex خطی، بدون ReDoS، برای endpoint های public
- **`parboiled`** یا **`ANTLR`** — وقتی regex کافی نیست

### منابع برای ادامه:
- 📖 **Mastering Regular Expressions** (Jeffrey Friedl) — Bible regex
- 🌐 **regular-expressions.info** — مرجع کامل
- 🌐 **regex101.com** — هر روز یه regex واقعی تست کن
- 💻 **JavaDoc:** `java.util.regex.Pattern` — همه‌چیز رو بخون

---

## ۵.۱۰ 🏁 جمع‌بندی: ۷ قانون طلایی اعتبارسنجی

1. **`Pattern` استاتیک، `Matcher` local.** همیشه.
2. **`^$` بذار، حتی با `matches()`.** خوندن کد رو نجات می‌ده.
3. **Whitelist، نه blacklist.** «چی مجازه»، نه «چی مجاز نیست».
4. **`s != null` چک کن** و `strip()` بزن.
5. **`normalizeDigits()` قبل از اعتبارسنجی** — کاربر ایرانی ارقام فارسی می‌فرسته.
6. **Regex = اعتبارسنجی فرمت، نه منطق.** چک‌سام، سن، منطق کسب‌وکار → کد جاوا.
7. **تست کن، مخصوصاً ReDoS.** ورودی ۵۰ کاراکتری بد طراحی‌شده می‌تونه سرور رو بخوابونه.

---

## 🎯 تکلیف نهایی (اختیاری ولی خیلی پیشنهاد می‌کنم)

**پروژهٔ ۵.۷ (کلاس `FormValidator`) رو کامل بنویس** و بفرست. این تنها تکلیف دوره‌ست که همه‌چیز رو با هم تست می‌کنه:

- Regex (موبایل، ایمیل، کد ملی، کد پستی، تاریخ شمسی، رمز قوی)
- Lookahead (`(?!000)`, `(?=.*\d)`)
- Backreference (`(?!.*(\\d)\\1{4})`)
- Null safety
- `strip()` + `normalizeDigits()`
- منطق جاوا (چک‌سام، سن)
- پیام خطای دقیق

وقتی این رو نوشتی و تست کردی، **رسماً از دورهٔ Regex جاوا فارغ‌التحصیل شدی**. 🎓

---

سوالی داری؟ هر جایی گیر کردی، هر تمرینی که خواستی جوابش رو ببینی، بپرس. من هستم.

موفق باشی! 🚀
</div>



<!-- SOURCE: 6q.md -->
# File: 6q.md

# File: /pragraming/javaCore/RegularExpression/6q.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# 🎓 آزمون جامع دورهٔ Regular Expression در جاوا

**۴۰ سوال چهارگزینه‌ای** — از پایه تا پیشرفته، شامل همهٔ نکات و تله‌های دوره.

---

## 📋 دستورالعمل

- برای هر سوال **یک گزینه** انتخاب کن
- جواب‌ها در **انتهای آزمون** (بخش «کلید») هست — اول خودت جواب بده، بعد چک کن
- زمان پیشنهادی: **۴۵ دقیقه**
- نمرهٔ قبولی: **۲۸ از ۴۰** (۷۰٪)

---

## بخش ۱ — مبانی (سوال ۱ تا ۶)

### سوال ۱
تفاوت `matches()` و `find()` در جاوا چیست؟

- الف) هیچ تفاوتی ندارند
- ب) `matches()` کل رشته را با الگو مقایسه می‌کند، `find()` جستجو در زیررشته انجام می‌دهد
- ج) `find()` فقط برای رشته‌های کوتاه است
- د) `matches()` فقط برای الگوهای ساده است

---

### سوال ۲
کدام‌یک از عبارت‌های زیر **true** برمی‌گرداند؟

- الف) `"abc123".matches("\\d+")`
- ب) `"".matches("\\d+")`
- ج) `"abc123".matches(".*\\d+.*")`
- د) `"abc123".matches("\\d")`

---

### سوال ۳
برای نوشتن `\d` در یک String جاوا، چطور باید نوشت؟

- الف) `"\d"`
- ب) `"\\d"`
- ج) `"\\\d"`
- د) `"\d+"`

---

### سوال ۴
کد زیر چه چیزی چاپ می‌کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
System.out.println("a,b,c".split(",").length);
```

</div>


- الف) ۱
- ب) ۲
- ج) ۳
- د) خطا می‌دهد

---

### سوال ۵
کدام گزینه معادل `^abc$` با `matches()` است؟

- الف) `"abc".matches("^abc$")` و `"abc".matches("abc")` هر دو true هستند
- ب) فقط با `$` کار می‌کند
- ج) فقط با `^` کار می‌کند
- د) `matches()` بدون `^$` کار نمی‌کند

---

### سوال ۶
کدام گزینه برای اعتبارسنجی «دقیقاً ۸ رقم» درست است؟

- الف) `"^\\d+$"`
- ب) `"^\\d{8}$"`
- ج) `"[0-9]{8}"`
- د) `"\\d{8}"`

---

## بخش ۲ — کلاس‌های کاراکتری و کوانتیفایر (سوال ۷ تا ۱۵)

### سوال ۷
تفاوت `*` و `+` در regex چیست؟

- الف) هیچ تفاوتی ندارند
- ب) `*` = صفر یا بیشتر، `+` = یک یا بیشتر
- ج) `*` = یک یا بیشتر، `+` = صفر یا بیشتر
- د) `*` فقط برای اعداد است

---

### سوال ۸
`"".matches("a*")` چه برمی‌گرداند؟

- الف) `true`
- ب) `false`
- ج) خطا
- د) به طول رشته بستگی دارد

---

### سوال ۹
کدام گزینه **همهٔ** حروف کوچک انگلیسی را match می‌کند؟

- الف) `[a-Z]`
- ب) `[A-z]`
- ج) `[a-z]`
- د) `[^A-Z]`

---

### سوال ۱۰
کدام regex با `"hello"` **match نمی‌شود**؟

- الف) `"^[a-z]+$"`
- ب) `"^\\w+$"`
- ج) `"^hello$"`
- د) `"^\\d+$"`

---

### سوال ۱۱
کد زیر چه چیزی چاپ می‌کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
System.out.println("12345".matches("^\\d{3,5}$"));
```

</div>


- الف) `true`
- ب) `false`
- ج) خطا
- د) `"12345"`

---

### سوال ۱۲
تفاوت `[abc]` و `(abc)` چیست؟

- الف) هیچ تفاوتی ندارند
- ب) `[abc]` = یکی از a، b، c — `(abc)` = رشتهٔ "abc"
- ج) `[abc]` فقط برای اعداد است
- د) `(abc)` فقط برای گروه‌بندی است نه match

---

### سوال ۱۳
کدام گزینه `-` را **به‌درستی** به‌عنوان کاراکتر مجاز در کد پستی (بین ارقام) استفاده می‌کند؟

- الف) `[0-9-]{10}`
- ب) `\d{5}-?\d{5}`
- ج) `[0-9\-]{10}`
- د) `\d+-?\d+`

---

### سوال ۱۴
تفاوت `.*` و `.*?` چیست؟

- الف) هیچ تفاوتی ندارند
- ب) `.*` greedy (بیشترین)، `.*?` lazy (کمترین)
- ج) `.*?` برای اعداد است
- د) `.*` فقط برای یک خط است

---

### سوال ۱۵
کدام گزینه `ab` یا `abb` یا `abbb` را match می‌کند ولی `a` را نه؟

- الف) `ab*`
- ب) `ab+`
- ج) `ab?`
- د) `a+b`

---

## بخش ۳ — گروه‌ها و Backreference (سوال ۱۶ تا ۲۱)

### سوال ۱۶
در regex `(\d{4})-(\d{2})-(\d{2})`، گروه ۲ چه چیزی را برمی‌گرداند؟

- الف) سال
- ب) ماه
- ج) روز
- د) کل تاریخ

---

### سوال ۱۷
تفاوت `(abc)` و `(?:abc)` چیست؟

- الف) هیچ تفاوتی ندارند
- ب) `(abc)` گروه شماره‌دار می‌سازد، `(?:abc)` فقط گروه‌بندی بدون شمارش
- ج) `(?:abc)` فقط در جاوا کار می‌کند
- د) `(abc)` سریع‌تر است

---

### سوال ۱۸
کدام گزینه برای استخراج نام گروه در جاوا درست است؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Pattern p = Pattern.compile("(?<year>\\d{4})-(?<month>\\d{2})");
Matcher m = p.matcher("2024-03");
```

</div>


- الف) `m.group(1)`
- ب) `m.group("year")`
- ج) `m.get("year")`
- د) `m.group(<year>)`

---

### سوال ۱۹
الگوی `(.)\\1` چه چیزی را match می‌کند؟

- الف) هر کاراکتر و بعدش یک رقم
- ب) هر کاراکتر و بلافاصله همون کاراکتر دوباره (مثل `aa`, `bb`)
- ج) هر کاراکتر دو بار جدا از هم
- د) دو کاراکتر متفاوت

---

### سوال ۲۰
در `replaceAll`، کدام گزینه گروه ۱ را به‌درستی استفاده می‌کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
"ali rezaei".replaceAll("(\\w+)\\s+(\\w+)", "???");
```

</div>


- الف) `"$1, $2"`
- ب) `"\\1, \\2"`
- ج) `"$0, $1"`
- د) `"\1, \2"`

---

### سوال ۲۱
الگوی `^(?!000)\d{10}$` چه چیزی را اعتبارسنجی می‌کند؟

- الف) ۱۰ رقم که با ۰۰۰ شروع نشود
- ب) ۱۰ رقم که شامل ۰۰۰ نباشد
- ج) ۱۰ رقم که با ۰۰۰ شروع شود
- د) ۱۳ رقم

---

## بخش ۴ — Lookaround (سوال ۲۲ تا ۲۸)

### سوال ۲۲
تفاوت `(?=...)` و `(?!...)` چیست؟

- الف) هر دو یکسان
- ب) `(?=...)` = positive lookahead، `(?!...)` = negative lookahead
- ج) `(?=...)` فقط برای lookbehind است
- د) `(?!...)` در جاوا پشتیبانی نمی‌شود

---

### سوال ۲۳
الگوی `"^(?=.*[A-Z])(?=.*\\d).{8,}$"` چه چیزی را الزام می‌کند؟

- الف) فقط حرف بزرگ
- ب) فقط رقم
- ج) حداقل ۸ کاراکتر + حداقل یک حرف بزرگ + حداقل یک رقم
- د) دقیقاً ۸ کاراکتر

---

### سوال ۲۴
الگوی `(?<=\$)\d+` چه چیزی را match می‌کند؟

- الف) `$` به‌تنهایی
- ب) اعدادی که بعد از `$` می‌آیند (بدون match کردن `$`)
- ج) اعدادی که قبل از `$` می‌آیند
- د) هر چیزی بعد از `$`

---

### سوال ۲۵
کدام گزینه در Lookbehind جاوا **خطا** ایجاد می‌کند؟

- الف) `(?<=\$)\d+`
- ب) `(?<=\\d{3})abc`
- ج) `(?<=\\d+)abc`
- د) `(?<=\\d{1,10})abc`

---

### سوال ۲۶
الگوی `"^(?!.*[<>\"']).+$"` چه چیزی را رد می‌کند؟

- الف) رشته‌هایی که شامل `<`، `>`، `"` یا `'` هستند
- ب) رشته‌های خالی
- ج) رشته‌هایی که با `<` شروع می‌شوند
- د) رشته‌های بلند

---

### سوال ۲۷
Lookahead و Lookbehind چه تفاوتی با `*` و `+` دارند؟

- الف) هیچ تفاوتی ندارند
- ب) Lookaround صفر کاراکتر مصرف می‌کند (zero-width)، کوانتیفایر کاراکتر مصرف می‌کند
- ج) Lookaround سریع‌تر است
- د) Lookaround فقط برای اعداد کار می‌کند

---

### سوال ۲۸
الگوی `^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Z]+$` چه رفتاری دارد؟

- الف) هر پسورد قوی را قبول می‌کند
- ب) هیچ‌وقت match نمی‌شود (تناقض بین lookahead ها و `[A-Z]+`)
- ج) فقط پسوردهای ساده را قبول می‌کند
- د) فقط در جاوا کار می‌کند

---

## بخش ۵ — Flagها و Unicode (سوال ۲۹ تا ۳۲)

### سوال ۲۹
کدام Flag باعث می‌شود `.` با `\n` هم match کند؟

- الف) `Pattern.MULTILINE`
- ب) `Pattern.CASE_INSENSITIVE`
- ج) `Pattern.DOTALL`
- د) `Pattern.UNICODE_CASE`

---

### سوال ۳۰
کد زیر چه چیزی چاپ می‌کند؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
System.out.println("سلام".matches("\\w+"));
```

</div>


- الف) `true`
- ب) `false` (چون `\w` پیش‌فرض فقط ASCII است)
- ج) خطا
- د) `"سلام"`

---

### سوال ۳۱
کدام گزینه `\w` را Unicode-aware می‌کند؟

- الف) `Pattern.MULTILINE`
- ب) `Pattern.UNICODE_CHARACTER_CLASS` یا `(?U)`
- ج) `Pattern.DOTALL`
- د) `Pattern.CASE_INSENSITIVE`

---

### سوال ۳۲
در `Pattern.CASE_INSENSITIVE`، برای اعمال روی حروف Unicode، به کدام Flag هم نیاز است؟

- الف) `Pattern.MULTILINE`
- ب) `Pattern.DOTALL`
- ج) `Pattern.UNICODE_CASE`
- د) `Pattern.LITERAL`

---

## بخش ۶ — Performance و ReDoS (سوال ۳۳ تا ۳۶)

### سوال ۳۳
کدام کد از نظر performance **بهتر** است برای اعتبارسنجی تکراری؟

- الف) `input.matches("^\\d+$")` در هر بار
- ب) `Pattern.compile("^\\d+$")` در هر بار
- ج) `private static final Pattern P = Pattern.compile("^\\d+$");` و `P.matcher(input).matches()`
- د) `input.contains("0")`

---

### سوال ۳۴
کدام الگو **مستعد catastrophic backtracking** است؟

- الف) `^\\d+$`
- ب) `^(\\d+)+$`
- ج) `^\\d{8}$`
- د) `^[a-z]+$`

---

### سوال ۳۵
کدام گزینه برای رفع ReDoS در `^(a+)+$` **بهترین** است؟

- الف) `^(a++)+$` (possessive)
- ب) `^(?>a+)+$` (atomic)
- ج) `^a+$` (بازنویسی الگو)
- د) هر سه کار می‌کنند، ولی «ج» بهترین است

---

### سوال ۳۶
`Matcher` در جاوا چه ویژگی thread-safety دارد؟

- الف) thread-safe است
- ب) thread-safe نیست — باید local ساخته شود
- ج) فقط با `synchronized` thread-safe می‌شود
- د) فقط در یک thread اجرا می‌شود

---

## بخش ۷ — اعتبارسنجی واقعی و نکات عملی (سوال ۳۷ تا ۴۰)

### سوال ۳۷
قبل از اعتبارسنجی موبایل، چرا باید `normalizeDigits()` صدا زد؟

- الف) چون `\d` فقط با ارقام فارسی کار می‌کند
- ب) چون کاربر ایرانی ممکن است `۰۹۱۲۳...` (ارقام فارسی) بفرستد و `\d` پیش‌فرض فقط ASCII را می‌گیرد
- ج) چون regex به ارقام فارسی حساس است
- د) چون جاوا ارقام فارسی را پشتیبانی نمی‌کند

---

### سوال ۳۸
تفاوت `trim()` و `strip()` در جاوا چیست؟

- الف) هیچ تفاوتی ندارند
- ب) `strip()` Unicode-aware است (NBSP و ... را هم حذف می‌کند)، `trim()` فقط ASCII
- ج) `trim()` سریع‌تر است
- د) `strip()` فقط در Java 8 است

---

### سوال ۳۹
الگوی `^(?!000)\\d{10}$` برای کد ملی چرا **کافی نیست**؟

- الف) طول را چک نمی‌کند
- ب) فقط format را چک می‌کند، چک‌سام را نه — چک‌سام نیاز به منطق جاوا دارد
- ج) با ارقام فارسی کار نمی‌کند
- د) هیچ اشکالی ندارد

---

### سوال ۴۰
بهترین راه برای جلوگیری از ReDoS در endpoint عمومی چیست؟

- الف) ورودی را کوتاه کن
- ب) از `matches()` استفاده کن
- ج) از کتابخانه‌ای مثل `re2j` (regex خطی، بدون backtracking) یا timeout استفاده کن
- د) فقط از `find()` استفاده کن

---

## 📊 کلید جواب‌ها

<details>
<summary>🎯 کلیک کن برای دیدن جواب‌ها و توضیحات</summary>

| سوال | جواب | توضیح |
|------|------|-------|
| ۱ | **ب** | `matches()` = کل رشته، `find()` = زیررشته |
| ۲ | **ج** | `.*\d+.*` یعنی «هرچیزی، رقم، هرچیزی» |
| ۳ | **ب** | `\` در جاوا escape می‌شود → `"\\d"` |
| ۴ | **ج** | `split(",")` روی `"a,b,c"` → ۳ عنصر |
| ۵ | **الف** | `matches()` خودش anchor ذاتی دارد |
| ۶ | **ب** | `^\d{8}$` = دقیقاً ۸ رقم |
| ۷ | **ب** | `*` = ۰+، `+` = ۱+ |
| ۸ | **الف** | `a*` = صفر یا بیشتر → رشته خالی هم می‌گیرد |
| ۹ | **ج** | `[a-z]` = فقط حروف کوچک |
| ۱۰ | **د** | `^\d+$` فقط ارقام، `hello` حرف است |
| ۱۱ | **الف** | `\d{3,5}` = بین ۳ تا ۵ رقم، `12345` = ۵ رقم ✅ |
| ۱۲ | **ب** | `[...]` = یکی از، `(...)` = گروه (رشته کامل) |
| ۱۳ | **ب** | `-?` = خط تیرهٔ اختیاری، `[0-9-]` یعنی یکی از رقم یا دش |
| ۱۴ | **ب** | `?` بعد از کوانتیفایر = lazy |
| ۱۵ | **ب** | `+` = حداقل یکی، `a` تنها را match نمی‌کند |
| ۱۶ | **ب** | گروه ۱ = سال، گروه ۲ = ماه، گروه ۳ = روز |
| ۱۷ | **ب** | `(?:...)` = غیرشمارشی |
| ۱۸ | **ب** | `m.group("year")` با گروه نام‌دار |
| ۱۹ | **ب** | `\1` = backreference به همون کاراکتر |
| ۲۰ | **الف** | `$1` و `$2` در replacement |
| ۲۱ | **الف** | `(?!000)` = «با ۰۰۰ شروع نشو» |
| ۲۲ | **ب** | `=` positive، `!` negative |
| ۲۳ | **ج** | دو lookahead + `.{8,}` = حداقل ۸ + شرط‌ها |
| ۲۴ | **ب** | Lookbehind به چپ نگاه می‌کند، `$` را match نمی‌کند |
| ۲۵ | **ج** | Lookbehind با `+` در جاوا طول نامحدود → خطا |
| ۲۶ | **الف** | `(?!.*[<>"'])` = «نباید هیچ‌جا این‌ها باشند» |
| ۲۷ | **ب** | Lookaround = zero-width |
| ۲۸ | **ب** | `[A-Z]+` یعنی فقط حروف بزرگ، ولی `(?=.*[a-z])` حرف کوچک می‌خواهد → تناقض |
| ۲۹ | **ج** | `DOTALL` = `.` با `\n` |
| ۳۰ | **ب** | `\w` پیش‌فرض ASCII، `سلام` فارسی = false |
| ۳۱ | **ب** | `UNICODE_CHARACTER_CLASS` یا `(?U)` |
| ۳۲ | **ج** | `UNICODE_CASE` لازم است |
| ۳۳ | **ج** | `static final Pattern` = کامپایل یک‌بار |
| ۳۴ | **ب** | `(\d+)+` = کوانتیفایر تودرتو با همون کاراکتر → ReDoS |
| ۳۵ | **د** | هر سه کار می‌کنند، ولی بازنویسی ساده‌ترین و امن‌ترین است |
| ۳۶ | **ب** | `Matcher` thread-safe نیست |
| ۳۷ | **ب** | `\d` پیش‌فرض ASCII است، ارقام فارسی متفاوت |
| ۳۸ | **ب** | `strip()` (Java 11+) Unicode-aware |
| ۳۹ | **ب** | `(?!000)` فقط format، چک‌سام نیاز به کد دارد |
| ۴۰ | **ج** | `re2j` یا timeout |

</details>

---

## 🏆 نحوهٔ ارزیابی

| نمره | سطح |
|------|-----|
| ۳۶-۴۰ | **استاد** — می‌توانی codebase اعتبارسنجی یک پروژه را refactor کنی |
| ۳۰-۳۵ | **حرفه‌ای** — آماده کار در production |
| ۲۴-۲۹ | **خوب** — پایه محکم، فقط چند نکته را مرور کن |
| ۱۶-۲۳ | **متوسط** — جلسه‌های ۳ و ۴ را دوباره بخوان |
| < ۱۶ | **مبتدی** — دوره را از جلسهٔ ۱ دوباره شروع کن |

---

## 🎯 بعد از آزمون

هر سوالی که اشتباه زدی، **همون جلسه** رو دوباره بخون:

| سوال اشتباه | مرور کن |
|-------------|---------|
| ۱-۶ | جلسهٔ ۱ |
| ۷-۱۵ | جلسهٔ ۲ |
| ۱۶-۲۱ | جلسهٔ ۴ |
| ۲۲-۲۸ | جلسهٔ ۳ |
| ۲۹-۳۲ | جلسهٔ ۳ |
| ۳۳-۳۶ | جلسهٔ ۴ |
| ۳۷-۴۰ | جلسهٔ ۵ |

---

موفق باشی! 💪

نمره‌ات رو بفرست یا هر سوالی که اشتباه زدی، بگو تا دقیق‌تر توضیح بدم. 🚀
</div>



<!-- SOURCE: 7q.md -->
# File: 7q.md

# File: /pragraming/javaCore/RegularExpression/7q.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# 📚 ۳۰۰ مثال Regular Expression در جاوا

> ⚠️ **نکته مهم:** تمام الگوها در **فرم raw** نمایش داده شده‌اند. در String جاوا، هر `\` را باید `\\` بنویسی.
> مثال: `\d{8}` در جاوا `"\\d{8}"` نوشته می‌شود.

---

## 📊 بخش ۱ — اعداد (۱ تا ۳۵)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۱ | یک رقم | `\d` | `5` ✅ |
| ۲ | عدد صحیح با علامت | `-?\d+` | `-42` ✅ |
| ۳ | فقط عدد مثبت | `\d+` | `123` ✅ |
| ۴ | عدد اعشاری | `-?\d+\.\d+` | `3.14` ✅ |
| ۵ | عدد با کاما | `\d{1,3}(,\d{3})*` | `1,234,567` ✅ |
| ۶ | عدد با + یا - | `[+-]?\d+` | `+42` ✅ |
| ۷ | عدد علمی | `-?\d+(\.\d+)?[eE][+-]?\d+` | `1.5e10` ✅ |
| ۸ | باینری | `^[01]+$` | `1010` ✅ |
| ۹ | هگز | `^0x[0-9A-Fa-f]+$` | `0xFF` ✅ |
| ۱۰ | اکتال | `^0[0-7]+$` | `0755` ✅ |
| ۱۱ | عدد مثبت بدون صفر اول | `^[1-9]\d*$` | `42` ✅ |
| ۱۲ | عدد ۰ تا ۱۰۰ | `^(100\|[1-9]?\d)$` | `100` ✅ |
| ۱۳ | عدد ۱ تا ۱۰۰۰ | `^([1-9]\d{0,2}\|1000)$` | `1000` ✅ |
| ۱۴ | دقیقاً ۳ رقم | `^\d{3}$` | `123` ✅ |
| ۱۵ | قیمت با ۲ اعشار | `^\d+(\.\d{1,2})?$` | `99.99` ✅ |
| ۱۶ | رقم رومی | `^[IVXLCDM]+$` | `XIV` ✅ |
| ۱۷ | درصد | `^\d+(\.\d+)?%$` | `75%` ✅ |
| ۱۸ | قیمت با تومان | `^\d+\s*(تومان\|ریال)$` | `5000 تومان` ✅ |
| ۱۹ | عدد با صفر اول | `^0\d+$` | `007` ✅ |
| ۲۰ | IP ساده | `^(\d{1,3}\.){3}\d{1,3}$` | `192.168.1.1` ✅ |
| ۲۱ | IP معتبر | `^((25[0-5]\|2[0-4]\d\|1?\d?\d)\.){3}(25[0-5]\|2[0-4]\d\|1?\d?\d)$` | `192.168.1.1` ✅ |
| ۲۲ | پورت | `^\d{1,5}$` | `8080` ✅ |
| ۲۳ | سال میلادی | `^(19\|20)\d{2}$` | `2024` ✅ |
| ۲۴ | ماه | `^(0?[1-9]\|1[0-2])$` | `12` ✅ |
| ۲۵ | روز | `^(0?[1-9]\|[12]\d\|3[01])$` | `31` ✅ |
| ۲۶ | کد ملی ۱۰ رقمی | `^\d{10}$` | `1234567890` ✅ |
| ۲۷ | کارت بانکی | `^\d{16}$` | `6037991234567890` ✅ |
| ۲۸ | CVV | `^\d{3,4}$` | `123` ✅ |
| ۲۹ | عدد بزرگ با کاما | `^\d{1,3}(,\d{3})*(\.\d+)?$` | `1,234.56` ✅ |
| ۳۰ | تلفن بین‌المللی | `^\+?\d{10,15}$` | `+989121234567` ✅ |
| ۳۱ | سریال با خط تیره | `^\d{3}-\d{4}$` | `123-4567` ✅ |
| ۳۲ | کد پستی آمریکا | `^\d{5}(-\d{4})?$` | `12345-6789` ✅ |
| ۳۳ | عدد درصددار | `^[+-]?\d+(\.\d+)?%$` | `-5%` ✅ |
| ۳۴ | شماره پاسپورت | `^[A-Z]\d{8}$` | `A12345678` ✅ |
| ۳۵ | شماره بین دو عدد | `^\d+-\d+$` | `5-10` ✅ |

---

## 📊 بخش ۲ — حروف و کاراکترها (۳۶ تا ۶۰)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۳۶ | هر حرف انگلیسی | `^[a-zA-Z]+$` | `Hello` ✅ |
| ۳۷ | فقط حروف کوچک | `^[a-z]+$` | `hello` ✅ |
| ۳۸ | فقط حروف بزرگ | `^[A-Z]+$` | `HELLO` ✅ |
| ۳۹ | حروف و اعداد | `^[a-zA-Z0-9]+$` | `abc123` ✅ |
| ۴۰ | word (حرف/رقم/_) | `^\w+$` | `a_1` ✅ |
| ۴۱ | غیر word | `^\W+$` | `!@#` ✅ |
| ۴۲ | فضای خالی | `^\s+$` | `  \t\n` ✅ |
| ۴۳ | غیر فضای خالی | `^\S+$` | `abc` ✅ |
| ۴۴ | فقط ASCII | `^[\x00-\x7F]+$` | `abc` ✅ |
| ۴۵ | کاراکتر کنترلی | `[\x00-\x1F\x7F]` | `\n` ✅ |
| ۴۶ | حروف فارسی | `^[\u0600-\u06FF]+$` | `سلام` ✅ |
| ۴۷ | حروف عربی+فارسی | `^[\u0600-\u06FF\u0750-\u077F]+$` | `سلام` ✅ |
| ۴۸ | ایموجی | `[\uD800-\uDBFF][\uDC00-\uDFFF]` | `😀` ✅ |
| ۴۹ | کلمه حداقل ۳ حرف | `\b\w{3,}\b` | `hello` ✅ |
| ۵۰ | کلمه با A | `\bA\w*\b` | `Apple` ✅ |
| ۵۱ | کاراکتر تکراری | `(.)\1` | `aa` ✅ |
| ۵۲ | کاراکتر ۳ باره | `(.)\1{2}` | `aaa` ✅ |
| ۵۳ | صدای انگلیسی | `^[aeiou]+$` | `aeiou` ✅ |
| ۵۴ | صامت انگلیسی | `^[bcdfghjklmnpqrstvwxyz]+$` | `bcdf` ✅ |
| ۵۵ | فقط حروف | `^[a-zA-Z]+$` | `Test` ✅ |
| ۵۶ | حروف فارسی + فاصله | `^[\u0600-\u06FF\s]+$` | `سلام دنیا` ✅ |
| ۵۷ | محتوای b (bold) | `<b>.*?</b>` | `<b>bold</b>` ✅ |
| ۵۸ | حذف کاراکترهای کنترلی | `[\x00-\x1F]` | `\x00` ✅ |
| ۵۹ | کلمه با حرف بزرگ | `\b[A-Z]\w*\b` | `Hello` ✅ |
| ۶۰ | حرف یونیکد | `^\p{L}+$` | `سلام` ✅ (با UNICODE) |

---

## 📊 بخش ۳ — اعتبارسنجی کاربر (۶۱ تا ۱۰۰)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۶۱ | ایمیل ساده | `^[^\s@]+@[^\s@]+\.[^\s@]+$` | `a@b.com` ✅ |
| ۶۲ | ایمیل کاربردی | `^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$` | `ali@test.com` ✅ |
| ۶۳ | ایمیل سختگیرانه | `^[A-Za-z0-9](?:[A-Za-z0-9._-]{0,62}[A-Za-z0-9])?@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$` | `ali.r@gmail.com` ✅ |
| ۶۴ | نام کاربری | `^[a-zA-Z0-9_]{3,16}$` | `ali_123` ✅ |
| ۶۵ | نام کاربری بدون شروع با عدد | `^(?![0-9])\w{3,16}$` | `ali123` ✅ |
| ۶۶ | رمز ۸+ | `^.{8,}$` | `password` ✅ |
| ۶۷ | رمز متوسط | `^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$` | `Pass1234` ✅ |
| ۶۸ | رمز قوی | `^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).{8,}$` | `Pa$$1234` ✅ |
| ۶۹ | رمز محدوده | `^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,20}$` | `Pa$$word1` ✅ |
| ۷۰ | موبایل ایران | `^09\d{9}$` | `09123456789` ✅ |
| ۷۱ | موبایل +98 | `^\+989\d{9}$` | `+989121234567` ✅ |
| ۷۲ | تلفن ثابت | `^0\d{2,3}-?\d{7,8}$` | `021-12345678` ✅ |
| ۷۳ | کد ملی format | `^(?!000)\d{10}$` | `1234567890` ✅ |
| ۷۴ | کد پستی ایران | `^(?!0)(?!.*(\d)\1{4})\d{10}$` | `1234567890` ✅ |
| ۷۵ | شبا | `^IR\d{24}$` | `IR123456789012345678901234` ✅ |
| ۷۶ | URL ساده | `^https?://[^\s]+$` | `https://a.com` ✅ |
| ۷۷ | URL دقیق | `^https?://[\w-]+(\.[\w-]+)+([\w.,@?^=%&:/~+#-]*[\w@?^=%&/~+#-])?$` | `https://a.com/x` ✅ |
| ۷۸ | دامنه | `^([a-z0-9]+(-[a-z0-9]+)*\.)+[a-z]{2,}$` | `sub.test.com` ✅ |
| ۷۹ | زیردامنه | `^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)*$` | `a.b.c` ✅ |
| ۸۰ | کد پستی کانادا | `^[A-Za-z]\d[A-Za-z] ?\d[A-Za-z]\d$` | `K1A 0B1` ✅ |
| ۸۱ | SSN آمریکا | `^\d{3}-\d{2}-\d{4}$` | `123-45-6789` ✅ |
| ۸۲ | نام انگلیسی | `^[A-Za-z][A-Za-z\s'-]{1,49}$` | `Ali Rezaei` ✅ |
| ۸۳ | نام فارسی | `^[\u0600-\u06FF\s]{2,50}$` | `علی رضایی` ✅ |
| ۸۴ | تاریخ تولد | `^(19\|20)\d{2}-(0[1-9]\|1[0-2])-(0[1-9]\|[12]\d\|3[01])$` | `1990-05-20` ✅ |
| ۸۵ | کد امنیتی | `^\d{4,6}$` | `1234` ✅ |
| ۸۶ | ISBN-10 | `^\d{9}[\dX]$` | `0306406152` ✅ |
| ۸۷ | ISBN-13 | `^97[89]\d{10}$` | `9780306406157` ✅ |
| ۸۸ | کارت ویزا | `^4\d{12}(\d{3})?$` | `4111111111111111` ✅ |
| ۸۹ | کارت MasterCard | `^5[1-5]\d{14}$` | `5111111111111111` ✅ |
| ۹۰ | American Express | `^3[47]\d{13}$` | `378282246310005` ✅ |
| ۹۱ | کد ارز | `^[A-Z]{3}$` | `USD` ✅ |
| ۹۲ | کد کشور | `^[A-Z]{2}$` | `IR` ✅ |
| ۹۳ | نام فایل | `^[\w\-. ]{1,255}$` | `my-file.txt` ✅ |
| ۹۴ | کد تخفیف | `^[A-Z0-9]{6,12}$` | `SAVE2024` ✅ |
| ۹۵ | هشتگ | `^#[A-Za-z0-9_]+$` | `#java` ✅ |
| ۹۶ | mention | `^@[A-Za-z0-9_]+$` | `@user` ✅ |
| ۹۷ | slug | `^[a-z0-9]+(?:-[a-z0-9]+)*$` | `my-post-title` ✅ |
| ۹۸ | پایتخت | `^تهران$` | `تهران` ✅ |
| ۹۹ | OTP ۶ رقمی | `^\d{6}$` | `123456` ✅ |
| ۱۰۰ | PIN ۴ رقمی | `^\d{4}$` | `1234` ✅ |

---

## 📊 بخش ۴ — تاریخ و زمان (۱۰۱ تا ۱۲۰)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۱۰۱ | YYYY-MM-DD ساده | `^\d{4}-\d{2}-\d{2}$` | `2024-03-15` ✅ |
| ۱۰۲ | تاریخ معتبر | `^\d{4}-(0[1-9]\|1[0-2])-(0[1-9]\|[12]\d\|3[01])$` | `2024-03-15` ✅ |
| ۱۰۳ | YYYY/MM/DD | `^\d{4}/\d{2}/\d{2}$` | `2024/03/15` ✅ |
| ۱۰۴ | DD/MM/YYYY | `^(0[1-9]\|[12]\d\|3[01])/(0[1-9]\|1[0-2])/\d{4}$` | `15/03/2024` ✅ |
| ۱۰۵ | MM/DD/YYYY | `^(0[1-9]\|1[0-2])/(0[1-9]\|[12]\d\|3[01])/\d{4}$` | `03/15/2024` ✅ |
| ۱۰۶ | تاریخ شمسی | `^1[34]\d{2}[-/](0[1-9]\|1[0-2])[-/](0[1-9]\|[12]\d\|3[01])$` | `1403/05/22` ✅ |
| ۱۰۷ | HH:MM | `^([01]\d\|2[0-3]):[0-5]\d$` | `23:59` ✅ |
| ۱۰۸ | HH:MM:SS | `^([01]\d\|2[0-3]):[0-5]\d:[0-5]\d$` | `23:59:59` ✅ |
| ۱۰۹ | 12 ساعته | `^(0?[1-9]\|1[0-2]):[0-5]\d\s?[AP]M$` | `3:30 PM` ✅ |
| ۱۱۰ | ISO 8601 | `^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(Z\|[+-]\d{2}:\d{2})?$` | `2024-03-15T10:30:00Z` ✅ |
| ۱۱۱ | تاریخ + زمان | `^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$` | `2024-03-15 10:30:00` ✅ |
| ۱۱۲ | فقط سال | `^(19\|20\|21)\d{2}$` | `2024` ✅ |
| ۱۱۳ | فقط ماه | `^(0?[1-9]\|1[0-2])$` | `12` ✅ |
| ۱۱۴ | فقط روز | `^(0?[1-9]\|[12]\d\|3[01])$` | `31` ✅ |
| ۱۱۵ | بازه زمانی | `^([01]\d\|2[0-3]):[0-5]\d\s*-\s*([01]\d\|2[0-3]):[0-5]\d$` | `09:00-17:00` ✅ |
| ۱۱۶ | تاریخ نسبی | `^\d+\s+(روز\|هفته\|ماه\|سال)\s+پیش$` | `3 روز پیش` ✅ |
| ۱۱۷ | ماه اسمی | `^(January\|February\|March\|April\|May\|June\|July\|August\|September\|October\|November\|December)\s+\d{1,2},?\s+\d{4}$` | `March 15, 2024` ✅ |
| ۱۱۸ | مدت زمان | `^(\d+h)?\s*(\d+m)?\s*(\d+s)?$` | `1h 30m` ✅ |
| ۱۱۹ | timestamp ۱۳ رقمی | `^\d{13}$` | `1700000000000` ✅ |
| ۱۲۰ | timestamp ۱۰ رقمی | `^\d{10}$` | `1700000000` ✅ |

---

## 📊 بخش ۵ — اعتبارسنجی ایرانی (۱۲۱ تا ۱۴۵)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۱۲۱ | کد ملی | `^\d{10}$` | `0499370899` ✅ |
| ۱۲۲ | کد ملی format | `^(?!000)\d{10}$` | `1234567890` ✅ |
| ۱۲۳ | کد ملی کامل | (format + چک‌سام — نیاز به کد) | — |
| ۱۲۴ | موبایل | `^09\d{9}$` | `09123456789` ✅ |
| ۱۲۵ | موبایل کامل | `^(\+98\|0098\|98\|0)?9\d{9}$` | `+989121234567` ✅ |
| ۱۲۶ | موبایل با فاصله | `^(\+98\|0098\|98\|0)?[\s-]?9\d{2}[\s-]?\d{3}[\s-]?\d{4}$` | `0912-345-6789` ✅ |
| ۱۲۷ | تلفن تهران | `^021\d{8}$` | `02112345678` ✅ |
| ۱۲۸ | تلفن تهران با خط | `^021-?\d{8}$` | `021-12345678` ✅ |
| ۱۲۹ | تلفن ثابت ایران | `^0\d{2,3}-?\d{7,8}$` | `031-12345678` ✅ |
| ۱۳۰ | کد پستی ۱۰ رقمی | `^\d{10}$` | `1234567890` ✅ |
| ۱۳۱ | کد پستی معتبر | `^(?!0)\d{10}$` | `1234567890` ✅ |
| ۱۳۲ | کد پستی سختگیر | `^(?!0)(?!.*(\d)\1{4})\d{10}$` | `1234567890` ✅ |
| ۱۳۳ | شبا | `^IR\d{24}$` | `IR123456789012345678901234` ✅ |
| ۱۳۴ | شبا با فاصله | `^IR[\d\s]{24,30}$` | `IR12 3456 7890...` ✅ |
| ۱۳۵ | کارت ۱۶ رقمی | `^\d{16}$` | `6037991234567890` ✅ |
| ۱۳۶ | کارت با فاصله | `^\d{4}\s?\d{4}\s?\d{4}\s?\d{4}$` | `6037 9912 3456 7890` ✅ |
| ۱۳۷ | CVV2 | `^\d{3,4}$` | `123` ✅ |
| ۱۳۸ | تاریخ انقضای کارت | `^(0[1-9]\|1[0-2])\/\d{2}$` | `12/25` ✅ |
| ۱۳۹ | کد اقتصادی | `^\d{14}$` | `12345678901234` ✅ |
| ۱۴۰ | شناسه ملی | `^\d{11}$` | `12345678901` ✅ |
| ۱۴۱ | کد ملی یا شناسه | `^\d{10,11}$` | `1234567890` ✅ |
| ۱۴۲ | پلاک خودرو ایران | `^\d{2}\s?[ب-ی]\s?\d{3}\s?[ب-ی]{2}\s?\d{2}$` | `12 ب 345 ی 67` ✅ |
| ۱۴۳ | پلاک ساده | `^\d{2}[الف-ی]\d{3}[الف-ی]{2}\d{2}$` | `12ب345یی67` ✅ |
| ۱۴۴ | کد بورسی | `^[A-Z0-9]{8,12}$` | `ABCD123456` ✅ |
| ۱۴۵ | شماره بیمه | `^\d{10}$` | `1234567890` ✅ |

---

## 📊 بخش ۶ — مسیر فایل و URL (۱۴۶ تا ۱۷۰)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۱۴۶ | مسیر Unix ساده | `^(/[^/]+)+$` | `/home/user` ✅ |
| ۱۴۷ | مسیر Unix کامل | `^\/([\w-]+\/)*[\w-]*$` | `/home/user/file.txt` ✅ |
| ۱۴۸ | مسیر Windows | `^[A-Za-z]:\\(?:[^\\/:*?"<>|\r\n]+\\)*[^\\/:*?"<>|\r\n]*$` | `C:\Users\a.txt` ✅ |
| ۱۴۹ | نام فایل | `^[^/\\:*?"<>|]+$` | `myfile.txt` ✅ |
| ۱۵۰ | نام فایل محدود | `^[\w\-. ]{1,255}$` | `my-file.txt` ✅ |
| ۱۵۱ | پسوند txt | `\.txt$` | `a.txt` ✅ |
| ۱۵۲ | پسوند تصویر | `\.(jpg\|jpeg\|png\|gif\|bmp\|webp)$` | `a.jpg` ✅ |
| ۱۵۳ | پسوند ویدیو | `\.(mp4\|avi\|mkv\|mov\|wmv)$` | `a.mp4` ✅ |
| ۱۵۴ | پسوند صوتی | `\.(mp3\|wav\|flac\|aac\|ogg)$` | `a.mp3` ✅ |
| ۱۵۵ | پسوند سند | `\.(pdf\|doc\|docx\|xls\|xlsx\|ppt\|pptx)$` | `a.pdf` ✅ |
| ۱۵۶ | پسوند فشرده | `\.(zip\|rar\|7z\|tar\|gz)$` | `a.zip` ✅ |
| ۱۵۷ | هر پسوند | `^.+\.([a-zA-Z0-9]+)$` | `a.pdf` ✅ |
| ۱۵۸ | URL http(s) | `^https?:\/\/.+$` | `https://a.com` ✅ |
| ۱۵۹ | URL با پورت | `^https?:\/\/[^:\/]+(:\d+)?(\/.*)?$` | `http://a.com:8080/x` ✅ |
| ۱۶۰ | FTP | `^ftp:\/\/.+$` | `ftp://a.com` ✅ |
| ۱۶۱ | URL با query | `^https?:\/\/[^?]+\?([^=]+=[^&]*&?)+$` | `http://a.com?x=1` ✅ |
| ۱۶۲ | hash در URL | `#[^#]*$` | `http://a.com#sec` ✅ |
| ۱۶۳ | mailto | `^mailto:.+@.+$` | `mailto:a@b.com` ✅ |
| ۱۶۴ | SSH | `^ssh:\/\/.+$` | `ssh://a.com` ✅ |
| ۱۶۵ | دامنه .com | `\.com$` | `google.com` ✅ |
| ۱۶۶ | دامنه .ir | `\.ir$` | `test.ir` ✅ |
| ۱۶۷ | زیردامنه ساده | `^[\w-]+(\.[\w-]+)+$` | `a.b.com` ✅ |
| ۱۶۸ | IP:Port | `^\d{1,3}(\.\d{1,3}){3}:\d{1,5}$` | `192.168.1.1:80` ✅ |
| ۱۶۹ | IPv6 ساده | `^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$` | `2001:db8::1` ✅ |
| ۱۷۰ | MAC | `^([0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}$` | `00:11:22:33:44:55` ✅ |

---

## 📊 بخش ۷ — HTML / XML / JSON (۱۷۱ تا ۱۹۰)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۱۷۱ | تگ ساده | `<[^>]+>` | `<div>` ✅ |
| ۱۷۲ | تگ باز | `<\w+>` | `<div>` ✅ |
| ۱۷۳ | تگ بسته | `</\w+>` | `</div>` ✅ |
| ۱۷۴ | تگ با ویژگی | `<\w+(\s+\w+="[^"]*")*\s*/?>` | `<a href="x">` ✅ |
| ۱۷۵ | حذف تگ‌ها | `<[^>]*>` | `</p>` ✅ |
| ۱۷۶ | href | `href="([^"]*)"` | `href="x.com"` ✅ |
| ۱۷۷ | متن لینک | `<a[^>]*>(.*?)</a>` | `<a>click</a>` ✅ |
| ۱۷۸ | src تصویر | `<img[^>]*src="([^"]*)"[^>]*>` | `<img src="a.jpg">` ✅ |
| ۱۷۹ | تگ script | `<script[^>]*>[\s\S]*?</script>` | `<script>x</script>` ✅ |
| ۱۸۰ | تگ style | `<style[^>]*>[\s\S]*?</style>` | `<style>a{}</style>` ✅ |
| ۱۸۱ | کامنت HTML | `<!--[\s\S]*?-->` | `<!-- x -->` ✅ |
| ۱۸۲ | XML declaration | `<\?xml[^>]*\?>` | `<?xml?>` ✅ |
| ۱۸۳ | CDATA | `<!\[CDATA\[[\s\S]*?\]\]>` | `<![CDATA[x]]>` ✅ |
| ۱۸۴ | JSON string | `"([^"\\]\|\\.)*"` | `"key"` ✅ |
| ۱۸۵ | JSON number | `-?\d+(\.\d+)?([eE][+-]?\d+)?` | `3.14` ✅ |
| ۱۸۶ | JSON key | `"([^"\\]\|\\.)*"\s*:` | `"name":` ✅ |
| ۱۸۷ | boolean | `\b(true\|false)\b` | `true` ✅ |
| ۱۸۸ | null | `\bnull\b` | `null` ✅ |
| ۱۸۹ | JSON array | `\[[^\[\]]*\]` | `[1,2,3]` ✅ |
| ۱۹۰ | JSON object | `\{[^{}]*\}` | `{"a":1}` ✅ |

---

## 📊 بخش ۸ — لاگ و پردازش متن (۱۹۱ تا ۲۱۰)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۱۹۱ | IP در ابتدای لاگ | `^\d{1,3}(\.\d{1,3}){3}` | `192.168.1.1 - ...` ✅ |
| ۱۹۲ | timestamp لاگ | `\[\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}\]` | `[2024-03-15 10:30:00]` ✅ |
| ۱۹۳ | سطح لاگ | `\b(DEBUG\|INFO\|WARN\|ERROR\|FATAL)\b` | `ERROR` ✅ |
| ۱۹۴ | HTTP method | `\b(GET\|POST\|PUT\|DELETE\|PATCH)\b` | `POST` ✅ |
| ۱۹۵ | HTTP status | `\b([1-5]\d{2})\b` | `404` ✅ |
| ۱۹۶ | user agent | `"([^"]*)"\s*$` | `"Mozilla..."` ✅ |
| ۱۹۷ | URL در لاگ | `(GET\|POST)\s+(\S+)` | `GET /api/x` ✅ |
| ۱۹۸ | JSON در لاگ | `\{.*\}` | `{"x":1}` ✅ |
| ۱۹۹ | Exception | `\b\w+Exception\b` | `NullPointerException` ✅ |
| ۲۰۰ | stack trace | `\bat [\w.$]+\([\w.]+:\d+\)` | `at a.B.c(F:10)` ✅ |
| ۲۰۱ | CVE | `CVE-\d{4}-\d{4,}` | `CVE-2024-12345` ✅ |
| ۲۰۲ | UUID | `^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$` | `550e8400-e29b-41d4-a716-446655440000` ✅ |
| ۲۰۳ | MD5 | `^[a-f0-9]{32}$` | `d41d8cd98f00b204e9800998ecf8427e` ✅ |
| ۲۰۴ | SHA1 | `^[a-f0-9]{40}$` | `da39a3ee5e6b4b0d...` ✅ |
| ۲۰۵ | SHA256 | `^[a-f0-9]{64}$` | `e3b0c44298fc1c14...` ✅ |
| ۲۰۶ | SHA512 | `^[a-f0-9]{128}$` | `cf83e1357eefb8bd...` ✅ |
| ۲۰۷ | base64 | `^[A-Za-z0-9+/]*={0,2}$` | `SGVsbG8=` ✅ |
| ۲۰۸ | hex string | `^[0-9a-fA-F]+$` | `deadbeef` ✅ |
| ۲۰۹ | خط خالی | `^\s*$` | `   ` ✅ |
| ۲۱۰ | جمله | `^[A-Z][^.!?]*[.!?]$` | `Hello world.` ✅ |

---

## 📊 بخش ۹ — کد و برنامه‌نویسی (۲۱۱ تا ۲۳۵)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۲۱۱ | identifier جاوا | `^[a-zA-Z_$][a-zA-Z0-9_$]*$` | `myVar_1` ✅ |
| ۲۱۲ | نام کلاس | `^[A-Z][a-zA-Z0-9]*$` | `MyClass` ✅ |
| ۲۱۳ | نام متد | `^[a-z][a-zA-Z0-9]*$` | `getUser` ✅ |
| ۲۱۴ | ثابت | `^[A-Z][A-Z0-9_]*$` | `MAX_SIZE` ✅ |
| ۲۱۵ | import | `^import\s+[\w.]+;?$` | `import java.util.*;` ✅ |
| ۲۱۶ | package | `^package\s+[\w.]+;?$` | `package com.a.b;` ✅ |
| ۲۱۷ | تعریف کلاس | `\bclass\s+(\w+)` | `class Foo` ✅ |
| ۲۱۸ | تعریف متد | `\b(public\|private\|protected)?\s*(static\s+)?\w+\s+(\w+)\s*\(` | `public void run()` ✅ |
| ۲۱۹ | کامنت خطی | `//.*$` | `// comment` ✅ |
| ۲۲۰ | کامنت بلوکی | `/\*[\s\S]*?\*/` | `/* x */` ✅ |
| ۲۲۱ | string تک‌کوتیشنی | `'([^'\\]\|\\.)*'` | `'x'` ✅ |
| ۲۲۲ | string دوکوتیشنی | `"([^"\\]\|\\.)*"` | `"x"` ✅ |
| ۲۲۳ | عدد در کد | `\b\d+(\.\d+)?([eE][+-]?\d+)?\b` | `3.14` ✅ |
| ۲۲۴ | annotation | `@\w+(\([^)]*\))?` | `@Override` ✅ |
| ۲۲۵ | generic | `<[A-Z]\w*(,\s*[A-Z]\w*)*>` | `<String, Integer>` ✅ |
| ۲۲۶ | lambda | `\([^)]*\)\s*->\s*.+` | `(a) -> a+1` ✅ |
| ۲۲۷ | ternary | `\?[^:]+:` | `x ? y :` ✅ |
| ۲۲۸ | SQL SELECT | `(?i)^\s*SELECT\s+.+\s+FROM\s+` | `SELECT * FROM t` ✅ |
| ۲۲۹ | SQL INSERT | `(?i)^\s*INSERT\s+INTO\s+` | `INSERT INTO t` ✅ |
| ۲۳۰ | SQL UPDATE | `(?i)^\s*UPDATE\s+\w+\s+SET\s+` | `UPDATE t SET x` ✅ |
| ۲۳۱ | SQL DELETE | `(?i)^\s*DELETE\s+FROM\s+` | `DELETE FROM t` ✅ |
| ۲۳۲ | نام جدول SQL | `(?:FROM\|JOIN)\s+(\w+)` | `FROM users` ✅ |
| ۲۳۳ | XML tag | `<\/?[a-zA-Z_][\w.-]*` | `<user-name>` ✅ |
| ۲۳۴ | CSS class | `\.[\w-]+\s*\{` | `.btn {` ✅ |
| ۲۳۵ | CSS id | `#[\w-]+\s*\{` | `#main {` ✅ |

---

## 📊 بخش ۱۰ — Lookaround و Backreference (۲۳۶ تا ۲۶۵)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۲۳۶ | رمز با رقم | `^(?=.*\d).+$` | `abc1` ✅ |
| ۲۳۷ | رمز با بزرگ | `^(?=.*[A-Z]).+$` | `Abc` ✅ |
| ۲۳۸ | رمز با نماد | `^(?=.*[!@#$%^&*]).+$` | `a!` ✅ |
| ۲۳۹ | بدون فاصله | `^(?!.*\s).+$` | `abc` ✅ |
| ۲۴۰ | بدون کاراکتر ۳باره | `^(?!.*(.)\1{2}).+$` | `abc` ✅ |
| ۲۴۱ | بدون admin | `^(?!admin).+$` | `user` ✅ |
| ۲۴۲ | بدون کلمات رزرو | `^(?!(admin\|root\|test\|guest)$).+$` | `ali` ✅ |
| ۲۴۳ | بدون .exe | `^(?!.*\.exe$).+$` | `file.txt` ✅ |
| ۲۴۴ | بعد از $ | `(?<=\$)\d+` | در `$100` → `100` ✅ |
| ۲۴۵ | بعد از £ | `(?<=£)\d+` | در `£50` → `50` ✅ |
| ۲۴۶ | بعد از @ | `(?<=@)\w+` | در `@user` → `user` ✅ |
| ۲۴۷ | بعد از # | `(?<=#)\w+` | در `#java` → `java` ✅ |
| ۲۴۸ | قبل از نقطه | `.(?=\.)` | در `a.b` → `a` ✅ |
| ۲۴۹ | قبل از : | `\w+(?=:)` | در `key:value` → `key` ✅ |
| ۲۵۰ | کاراکتر ۳باره | `(.)\1{2}` | `aaa` ✅ |
| ۲۵۱ | کاراکتر ۴باره | `(.)\1{3}` | `aaaa` ✅ |
| ۲۵۲ | کلمه تکراری | `\b(\w+)\s+\1\b` | `hello hello` ✅ |
| ۲۵۳ | palindrome ۳ حرفی | `^(\w)\w?\1$` | `aba` ✅ |
| ۲۵۴ | palindrome ۵ حرفی | `^(\w)(\w)\w?\2\1$` | `abcba` ✅ |
| ۲۵۵ | حرف تکراری در کلمه | `\b\w*(\w)\1\w*\b` | `hello` ✅ |
| ۲۵۶ | کاراکتر قبل از پایان | `\w(?=$)` | در `abc` → `c` ✅ |
| ۲۵۷ | بدون رقم ۳باره | `^(?!.*(\d)\1{2}).+$` | `123` ✅ |
| ۲۵۸ | zip بدون ۴ صفر | `^\d{5}(?!0000)$` | `12345` ✅ |
| ۲۵۹ | بدون www | `^(?!www\.).+$` | `a.com` ✅ |
| ۲۶۰ | بدون 30 Feb | `^(?!.*02-30)(?!.*02-31).+$` | `2024-02-15` ✅ |
| ۲۶۱ | بدون صفر اول | `^(?!0)\d+$` | `42` ✅ |
| ۲۶۲ | دو کلمه تکراری | `\b(\w+)\s+\1\b` | `the the` ✅ |
| ۲۶۳ | حرف متوالی | `(.)\1` | `aa` ✅ |
| ۲۶۴ | عدد بدون صفر | `^(?!0)\d+$` | `42` ✅ |
| ۲۶۵ | کلمه با دو تکرار | `\b\w*(\w)\1\w*\b` | `book` ✅ |

---

## 📊 بخش ۱۱ — امنیت و توکن (۲۶۶ تا ۲۹۰)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۲۶۶ | پایتخت | `^تهران$` | `تهران` ✅ |
| ۲۶۷ | کد امنیتی ۴ رقمی | `^\d{4}$` | `1234` ✅ |
| ۲۶۸ | OTP ۶ رقمی | `^\d{6}$` | `123456` ✅ |
| ۲۶۹ | رمز با بزرگ | `^(?=.*[A-Z]).+$` | `Abc` ✅ |
| ۲۷۰ | بدون توالی | `^(?!.*(?:123\|abc\|qwe)).+$` | `xyz` ✅ |
| ۲۷۱ | بدون سال | `^(?!.*\d{4}).+$` | `abc` ✅ |
| ۲۷۲ | رمز قوی ۱۲+ | `^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^\w]).{12,}$` | `Pa$$word123x` ✅ |
| ۲۷۳ | PIN | `^\d{4}$` | `1234` ✅ |
| ۲۷۴ | JWT | `^[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+$` | `a.b.c` ✅ |
| ۲۷۵ | API key | `^[A-Za-z0-9]{32}$` | `abc...32chars` ✅ |
| ۲۷۶ | Bearer | `^Bearer\s+[\w-]+\.?[\w-]*\.?[\w-]*$` | `Bearer x.y.z` ✅ |
| ۲۷۷ | Basic auth | `^Basic\s+[A-Za-z0-9+/=]+$` | `Basic dXNlcg==` ✅ |
| ۲۷۸ | CSRF token | `^[a-f0-9]{32,64}$` | `abc123...` ✅ |
| ۲۷۹ | hex color | `^#([A-Fa-f0-9]{6}\|[A-Fa-f0-9]{3})$` | `#FF0000` ✅ |
| ۲۸۰ | rgb color | `^rgb\(\s*\d{1,3}\s*,\s*\d{1,3}\s*,\s*\d{1,3}\s*\)$` | `rgb(255,0,0)` ✅ |
| ۲۸۱ | rgba | `^rgba\(\s*\d{1,3}\s*,\s*\d{1,3}\s*,\s*\d{1,3}\s*,\s*(0\|1\|0?\.\d+)\s*\)$` | `rgba(0,0,0,0.5)` ✅ |
| ۲۸۲ | hsl | `^hsl\(\s*\d{1,3}\s*,\s*\d{1,3}%\s*,\s*\d{1,3}%\s*\)$` | `hsl(120,100%,50%)` ✅ |
| ۲۸۳ | slug | `^[a-z0-9]+(?:-[a-z0-9]+)*$` | `my-post` ✅ |
| ۲۸۴ | UUID v4 | `^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$` | `550e8400-e29b-41d4-a716-446655440000` ✅ |
| ۲۸۵ | MD5 | `^[a-f0-9]{32}$` | `d41d8cd9...` ✅ |
| ۲۸۶ | SHA-256 | `^[a-f0-9]{64}$` | `e3b0c442...` ✅ |
| ۲۸۷ | Base64 | `^(?:[A-Za-z0-9+/]{4})*(?:[A-Za-z0-9+/]{2}==\|[A-Za-z0-9+/]{3}=)?$` | `SGVsbG8=` ✅ |
| ۲۸۸ | WhatsApp | `^\+?\d{10,15}$` | `+989121234567` ✅ |
| ۲۸۹ | Telegram username | `^@?[A-Za-z0-9_]{5,32}$` | `@ali_123` ✅ |
| ۲۹۰ | Bitcoin address | `^[13][a-km-zA-HJ-NP-Z1-9]{25,34}$` | `1BvBMSEYstWetqTFn5Au4m4GFg7xJaNVN2` ✅ |

---

## 📊 بخش ۱۲ — الگوهای روزمره (۲۹۱ تا ۳۰۰)

| # | کاربرد | Regex | مثال |
|---|--------|-------|------|
| ۲۹۱ | هشتگ در متن | `#[A-Za-z0-9_]+` | `#java` ✅ |
| ۲۹۲ | mention در متن | `@[A-Za-z0-9_]+` | `@user` ✅ |
| ۲۹۳ | ایموجی | `[\uD800-\uDBFF][\uDC00-\uDFFF]` | `😀` ✅ |
| ۲۹۴ | ساعت | `\d{1,2}:\d{2}` | `10:30` ✅ |
| ۲۹۵ | قیمت با $ | `\$\d+(\.\d{2})?` | `$99.99` ✅ |
| ۲۹۶ | درصد | `\d+(\.\d+)?%` | `75%` ✅ |
| ۲۹۷ | کد کشور | `\+\d{1,3}` | `+98` ✅ |
| ۲۹۸ | جمله با نقطه | `^[^.]*\.$` | `Hello.` ✅ |
| ۲۹۹ | سوال | `^.+\?$` | `What?` ✅ |
| ۳۰۰ | تعجب | `^.+!$` | `Wow!` ✅ |

---

## 🎯 جمع‌بندی و نکات استفاده

### ✅ این مثال‌ها رو چطور استفاده کنی؟

1. **کپی کن و در `Pattern.compile()` بذار** — ولی یادت باشه `\` را در جاوا `\\` کنی
2. **همیشه تست کن** — در `regex101.com` یا `jshell`
3. **`^$` را برای اعتبارسنجی ننداز** — امن‌تره
4. **`static final Pattern`** برای استفاده مکرر
5. **`normalizeDigits` + `strip()`** قبل از اعتبارسنجی

### 🚨 تله‌های این لیست

| الگو | تله |
|------|-----|
| `\d+` برای کد ملی | چک‌سام را چک نمی‌کند — کد جاوا لازمه |
| `[0-9-]{10}` برای کد پستی | `-` را به عنوان کاراکتر مجاز می‌گیره — اشتباه |
| `.*` در ایمیل | blacklist، ناامن — از whitelist استفاده کن |
| `<.*>` برای HTML | greedy، همه را یک‌جا match می‌کنه — `.*?` lazy استفاده کن |
| `(.*)+` | 💀 ReDoS |
| `trim()` | Unicode-aware نیست — `strip()` استفاده کن |
| `\w` پیش‌فرض | فارسی را نمی‌گیره — `(?U)` لازمه |
| `matches()` روی `null` | NPE — اول null-check کن |

### 📖 مرجع سریع

| نماد | معنی |
|------|------|
| `\d` `\D` | رقم / غیر رقم |
| `\w` `\W` | word / غیر word |
| `\s` `\S` | space / غیر space |
| `.` | هر کاراکتری (به‌جز newline) |
| `*` `+` `?` | ۰+ / ۱+ / ۰ یا ۱ |
| `{n}` `{n,m}` | دقیقاً n / بین n تا m |
| `*?` `+?` | lazy |
| `*+` `++` | possessive |
| `()` `(?:)` `(?<name>)` | گروه شماره‌دار / بدون شمارش / نام‌دار |
| `(?=)` `(?!)` | lookahead |
| `(?<=)` `(?<!)` | lookbehind |
| `\1` `\k<name>` | backreference |
| `^` `$` | شروع / پایان |
| `(?i)` `(?m)` `(?s)` `(?U)` | flagهای inline |

---

**موفق باشی!** 🚀

اگه خواستی یه بخش خاص (مثلاً validation ایرانی یا URL) رو عمیق‌تر باز کنم، بگو.
</div>



<!-- SOURCE: 8q.md -->
# File: 8q.md

# File: /pragraming/javaCore/RegularExpression/8q.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# 📦 کلاس `RegexPatterns` — ۳۰۰ الگوی آماده با JavaDoc

این کلاس شامل تمام الگوهای دوره با **JavaDoc کامل**، سازمان‌دهی‌شده در **۱۲ زیرکلاس**، به‌همراه **متدهای کمکی** (null-safe، نرمال‌سازی ارقام فارسی، چک‌سام کد ملی).

> 📌 **نکته:** اسم پکیج را مطابق پروژه‌ت تغییر بده. فایل را با انکودینگ **UTF-8** ذخیره کن (برای الگوهای فارسی مثل `تهران`).

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
package com.example.util.regex;

import java.util.regex.Pattern;

/**
 * 300+ ready-to-use {@link Pattern} constants for common validation and
 * extraction tasks in Java.
 *
 * <p><b>Design notes:</b></p>
 * <ul>
 *   <li>All {@code Pattern}s are pre-compiled, immutable, and thread-safe.</li>
 *   <li>Reuse these constants instead of {@code String.matches()} (which recompiles on every call).</li>
 *   <li>Always null-check input; use {@link #matches(Pattern, String)} for convenience.</li>
 *   <li>For Persian input, call {@link #normalizeDigits(String)} before digit-based validators.</li>
 *   <li>Use {@code String#strip()} (Unicode-aware), not {@code trim()} (ASCII-only).</li>
 *   <li>Source file must be UTF-8 for patterns with Persian literals (e.g., {@code تهران}).</li>
 * </ul>
 *
 * <h2>Quick Start</h2>
 * <pre>{@code
 * import static com.example.util.regex.RegexPatterns.Users.*;
 *
 * if (matches(EMAIL_PRACTICAL, input)) {
 *     // ...
 * }
 * }</pre>
 *
 * @since 1.0
 */
public final class RegexPatterns {

    private RegexPatterns() {
        throw new AssertionError("Utility class - do not instantiate");
    }

    // ═══════════════════════════════════════════════════════════════════
    // Helper methods
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Null-safe equivalent of {@code pattern.matcher(input).matches()}.
     *
     * @param pattern the pattern
     * @param input   the input; may be {@code null}
     * @return {@code true} if input is non-null and matches
     */
    public static boolean matches(Pattern pattern, String input) {
        return input != null && pattern.matcher(input).matches();
    }

    /**
     * Null-safe {@code String.strip()}.
     *
     * @param input the input; may be {@code null}
     * @return stripped string, or {@code null}
     */
    public static String safeStrip(String input) {
        return input == null ? null : input.strip();
    }

    /**
     * Converts Persian ({@code ۰-۹}) and Arabic ({@code ٠-٩}) digits to
     * ASCII ({@code 0-9}). Other characters are preserved.
     *
     * @param input the input; may be {@code null}
     * @return normalized string, or {@code null}
     */
    public static String normalizeDigits(String input) {
        if (input == null) return null;
        StringBuilder sb = new StringBuilder(input.length());
        for (char c : input.toCharArray()) {
            if (c >= '\u06F0' && c <= '\u06F9')      sb.append((char) ('0' + (c - '\u06F0')));
            else if (c >= '\u0660' && c <= '\u0669') sb.append((char) ('0' + (c - '\u0660')));
            else                                     sb.append(c);
        }
        return sb.toString();
    }

    /**
     * Validates an Iranian national code (10 digits + checksum).
     * Handles Persian/Arabic digits via {@link #normalizeDigits(String)}.
     *
     * @param code the national code
     * @return {@code true} if format and checksum are valid
     */
    public static boolean isValidNationalCode(String code) {
        if (code == null) return false;
        String n = normalizeDigits(code.strip());
        if (!Iranian.NATIONAL_CODE.matcher(n).matches()) return false;
        int sum = 0;
        for (int i = 0; i < 9; i++) sum += (n.charAt(i) - '0') * (10 - i);
        int r = sum % 11, last = n.charAt(9) - '0';
        return (r < 2 && last == r) || (r >= 2 && last == 11 - r);
    }

    // ═══════════════════════════════════════════════════════════════════
    // 1. NUMBERS (1-35)
    // ═══════════════════════════════════════════════════════════════════

    /** Numeric patterns. */
    public static final class Numbers {
        private Numbers() { throw new AssertionError(); }

        /** A single digit {@code 0-9}. Example: {@code 5}. */
        public static final Pattern DIGIT = Pattern.compile("\\d");
        /** Signed integer. Example: {@code -42}. */
        public static final Pattern SIGNED_INTEGER = Pattern.compile("-?\\d+");
        /** Unsigned integer. Example: {@code 123}. */
        public static final Pattern UNSIGNED_INTEGER = Pattern.compile("\\d+");
        /** Decimal number. Example: {@code 3.14}. */
        public static final Pattern DECIMAL = Pattern.compile("-?\\d+\\.\\d+");
        /** Thousands-separated. Example: {@code 1,234,567}. */
        public static final Pattern NUMBER_WITH_COMMA = Pattern.compile("\\d{1,3}(,\\d{3})*");
        /** Number with optional sign. Example: {@code +42}. */
        public static final Pattern SIGNED_NUMBER = Pattern.compile("[+-]?\\d+");
        /** Scientific notation. Example: {@code 1.5e10}. */
        public static final Pattern SCIENTIFIC = Pattern.compile("-?\\d+(\\.\\d+)?[eE][+-]?\\d+");
        /** Binary. Example: {@code 1010}. */
        public static final Pattern BINARY = Pattern.compile("^[01]+$");
        /** Hexadecimal. Example: {@code 0xFF}. */
        public static final Pattern HEX = Pattern.compile("^0x[0-9A-Fa-f]+$");
        /** Octal. Example: {@code 0755}. */
        public static final Pattern OCTAL = Pattern.compile("^0[0-7]+$");
        /** Positive integer without leading zero. Example: {@code 42}. */
        public static final Pattern POSITIVE_NO_LEADING_ZERO = Pattern.compile("^[1-9]\\d*$");
        /** Integer 0-100. Example: {@code 100}. */
        public static final Pattern RANGE_0_100 = Pattern.compile("^(100|[1-9]?\\d)$");
        /** Integer 1-1000. Example: {@code 1000}. */
        public static final Pattern RANGE_1_1000 = Pattern.compile("^([1-9]\\d{0,2}|1000)$");
        /** Exactly 3 digits. Example: {@code 123}. */
        public static final Pattern THREE_DIGITS = Pattern.compile("^\\d{3}$");
        /** Price with up to 2 decimals. Example: {@code 99.99}. */
        public static final Pattern PRICE_TWO_DECIMALS = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
        /** Roman numeral. Example: {@code XIV}. */
        public static final Pattern ROMAN_NUMERAL = Pattern.compile("^[IVXLCDM]+$");
        /** Percentage. Example: {@code 75%}. */
        public static final Pattern PERCENTAGE = Pattern.compile("^\\d+(\\.\\d+)?%$");
        /** Amount with unit. Example: {@code 5000 تومان}. */
        public static final Pattern PRICE_WITH_UNIT = Pattern.compile("^\\d+\\s*(تومان|ریال)$");
        /** Number with leading zeros. Example: {@code 007}. */
        public static final Pattern LEADING_ZERO_NUMBER = Pattern.compile("^0\\d+$");
        /** Simple IPv4 (no range check). Example: {@code 192.168.1.1}. */
        public static final Pattern IP_SIMPLE = Pattern.compile("^(\\d{1,3}\\.){3}\\d{1,3}$");
        /** Strict IPv4 (0-255 per octet). Example: {@code 192.168.1.1}. */
        public static final Pattern IP_STRICT = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|1?\\d?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1?\\d?\\d)$");
        /** Network port. Example: {@code 8080}. */
        public static final Pattern PORT = Pattern.compile("^\\d{1,5}$");
        /** Year 1900-2099. Example: {@code 2024}. */
        public static final Pattern YEAR = Pattern.compile("^(19|20)\\d{2}$");
        /** Month 1-12. Example: {@code 12}. */
        public static final Pattern MONTH = Pattern.compile("^(0?[1-9]|1[0-2])$");
        /** Day 1-31. Example: {@code 31}. */
        public static final Pattern DAY = Pattern.compile("^(0?[1-9]|[12]\\d|3[01])$");
        /** Exactly 10 digits. Example: {@code 1234567890}. */
        public static final Pattern TEN_DIGITS = Pattern.compile("^\\d{10}$");
        /** 16-digit card number. Example: {@code 6037991234567890}. */
        public static final Pattern CREDIT_CARD_16 = Pattern.compile("^\\d{16}$");
        /** CVV (3-4 digits). Example: {@code 123}. */
        public static final Pattern CVV = Pattern.compile("^\\d{3,4}$");
        /** Large number with comma decimals. Example: {@code 1,234.56}. */
        public static final Pattern LARGE_NUMBER = Pattern.compile("^\\d{1,3}(,\\d{3})*(\\.\\d+)?$");
        /** International phone (10-15 digits, optional +). Example: {@code +989121234567}. */
        public static final Pattern INTERNATIONAL_PHONE = Pattern.compile("^\\+?\\d{10,15}$");
        /** Serial like XXX-XXXX. Example: {@code 123-4567}. */
        public static final Pattern SERIAL_NUMBER = Pattern.compile("^\\d{3}-\\d{4}$");
        /** US ZIP. Example: {@code 12345-6789}. */
        public static final Pattern US_ZIP = Pattern.compile("^\\d{5}(-\\d{4})?$");
        /** Signed percentage. Example: {@code -5%}. */
        public static final Pattern SIGNED_PERCENTAGE = Pattern.compile("^[+-]?\\d+(\\.\\d+)?%$");
        /** Passport number. Example: {@code A12345678}. */
        public static final Pattern PASSPORT_NUMBER = Pattern.compile("^[A-Z]\\d{8}$");
        /** Range like 5-10. Example: {@code 5-10}. */
        public static final Pattern RANGE_TWO_NUMBERS = Pattern.compile("^\\d+-\\d+$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 2. CHARACTERS (36-60)
    // ═══════════════════════════════════════════════════════════════════

    /** Character class patterns. */
    public static final class Characters {
        private Characters() { throw new AssertionError(); }

        /** English letters only. Example: {@code Hello}. */
        public static final Pattern LETTERS = Pattern.compile("^[a-zA-Z]+$");
        /** Lowercase only. Example: {@code hello}. */
        public static final Pattern LOWERCASE = Pattern.compile("^[a-z]+$");
        /** Uppercase only. Example: {@code HELLO}. */
        public static final Pattern UPPERCASE = Pattern.compile("^[A-Z]+$");
        /** Letters and digits. Example: {@code abc123}. */
        public static final Pattern ALPHANUMERIC = Pattern.compile("^[a-zA-Z0-9]+$");
        /** Word characters (ASCII). Example: {@code a_1}. */
        public static final Pattern WORD = Pattern.compile("^\\w+$");
        /** Non-word characters. Example: {@code !@#}. */
        public static final Pattern NON_WORD = Pattern.compile("^\\W+$");
        /** Whitespace only. Example: {@code \t\n}. */
        public static final Pattern WHITESPACE = Pattern.compile("^\\s+$");
        /** Non-whitespace. Example: {@code abc}. */
        public static final Pattern NON_WHITESPACE = Pattern.compile("^\\S+$");
        /** Printable ASCII. Example: {@code abc123}. */
        public static final Pattern ASCII = Pattern.compile("^[\\x00-\\x7F]+$");
        /** Control character. Example: {@code \n}. */
        public static final Pattern CONTROL_CHAR = Pattern.compile("[\\x00-\\x1F\\x7F]");
        /** Persian/Arabic letters. Example: {@code سلام}. */
        public static final Pattern PERSIAN_LETTERS = Pattern.compile("^[\\u0600-\\u06FF]+$");
        /** Arabic + extended block. Example: {@code سلام}. */
        public static final Pattern ARABIC_PERSIAN_LETTERS = Pattern.compile("^[\\u0600-\\u06FF\\u0750-\\u077F]+$");
        /** Emoji (surrogate pair). Example: {@code 😀}. */
        public static final Pattern EMOJI = Pattern.compile("[\\uD800-\\uDBFF][\\uDC00-\\uDFFF]");
        /** Word with 3+ chars. Example: {@code hello}. */
        public static final Pattern WORD_MIN_3 = Pattern.compile("\\b\\w{3,}\\b");
        /** Word starting with 'A'. Example: {@code Apple}. */
        public static final Pattern WORD_STARTING_A = Pattern.compile("\\bA\\w*\\b");
        /** Any char repeated twice. Example: {@code aa}. */
        public static final Pattern REPEATED_CHAR = Pattern.compile("(.)\\1");
        /** Char repeated 3 times. Example: {@code aaa}. */
        public static final Pattern CHAR_THREE_TIMES = Pattern.compile("(.)\\1{2}");
        /** Vowels only. Example: {@code aeiou}. */
        public static final Pattern VOWELS = Pattern.compile("^[aeiou]+$");
        /** Consonants only. Example: {@code bcdf}. */
        public static final Pattern CONSONANTS = Pattern.compile("^[bcdfghjklmnpqrstvwxyz]+$");
        /** Any letters. Example: {@code Test}. */
        public static final Pattern ONLY_LETTERS = Pattern.compile("^[a-zA-Z]+$");
        /** Persian letters + whitespace. Example: {@code سلام دنیا}. */
        public static final Pattern PERSIAN_WITH_SPACE = Pattern.compile("^[\\u0600-\\u06FF\\s]+$");
        /** HTML bold content (lazy). Example: {@code <b>bold</b>}. */
        public static final Pattern HTML_BOLD = Pattern.compile("<b>.*?</b>");
        /** Control characters. Example: {@code \x00}. */
        public static final Pattern CONTROL_CHARS = Pattern.compile("[\\x00-\\x1F]");
        /** Capitalized word. Example: {@code Hello}. */
        public static final Pattern WORD_CAPITALIZED = Pattern.compile("\\b[A-Z]\\w*\\b");
        /** Unicode letters (works for Persian). Example: {@code سلام}. */
        public static final Pattern UNICODE_LETTERS = Pattern.compile("^\\p{L}+$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 3. USERS (61-100)
    // ═══════════════════════════════════════════════════════════════════

    /** User account validation patterns. */
    public static final class Users {
        private Users() { throw new AssertionError(); }

        /** Simple email. Example: {@code a@b.com}. */
        public static final Pattern EMAIL_SIMPLE = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
        /** Practical email. Example: {@code ali@test.com}. */
        public static final Pattern EMAIL_PRACTICAL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
        /** Strict email (no leading/trailing dot, no consecutive dots). */
        public static final Pattern EMAIL_STRICT = Pattern.compile(
            "^[A-Za-z0-9](?:[A-Za-z0-9._-]{0,62}[A-Za-z0-9])?@" +
            "[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?" +
            "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$");
        /** Username (3-16 word chars). Example: {@code ali_123}. */
        public static final Pattern USERNAME = Pattern.compile("^[a-zA-Z0-9_]{3,16}$");
        /** Username not starting with a digit. Example: {@code ali123}. */
        public static final Pattern USERNAME_NOT_STARTING_DIGIT = Pattern.compile("^(?![0-9])\\w{3,16}$");
        /** Password min 8 chars. Example: {@code password}. */
        public static final Pattern PASSWORD_MIN_8 = Pattern.compile("^.{8,}$");
        /** Medium password: lower + upper + digit, min 8. Example: {@code Pass1234}. */
        public static final Pattern PASSWORD_MEDIUM = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$");
        /** Strong: lower+upper+digit+symbol, min 8. Example: {@code Pa$$1234}. */
        public static final Pattern PASSWORD_STRONG = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).{8,}$");
        /** Strong with bounded length 8-20. Example: {@code Pa$$word1}. */
        public static final Pattern PASSWORD_STRONG_BOUNDED = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,20}$");
        /** Iranian mobile. Example: {@code 09123456789}. */
        public static final Pattern IRAN_MOBILE = Pattern.compile("^09\\d{9}$");
        /** Iranian mobile in intl format. Example: {@code +989121234567}. */
        public static final Pattern IRAN_MOBILE_INTL = Pattern.compile("^\\+989\\d{9}$");
        /** Iranian landline. Example: {@code 021-12345678}. */
        public static final Pattern IRAN_LANDLINE = Pattern.compile("^0\\d{2,3}-?\\d{7,8}$");
        /** Iranian national code format (10 digits, no 000 prefix). */
        public static final Pattern NATIONAL_CODE_FORMAT = Pattern.compile("^(?!000)\\d{10}$");
        /** Iranian postal code (no leading 0, no 5 repeated digits). */
        public static final Pattern IRAN_POSTAL_CODE = Pattern.compile("^(?!0)(?!.*(\\d)\\1{4})\\d{10}$");
        /** IBAN/Sheba (IR + 24 digits). Example: {@code IR123...}. */
        public static final Pattern IRAN_SHEBA = Pattern.compile("^IR\\d{24}$");
        /** Simple URL. Example: {@code https://a.com}. */
        public static final Pattern URL_SIMPLE = Pattern.compile("^https?://[^\\s]+$");
        /** Detailed URL. Example: {@code https://a.com/x?y=1}. */
        public static final Pattern URL_DETAILED = Pattern.compile(
            "^https?://[\\w-]+(\\.[\\w-]+)+([\\w.,@?^=%&:/~+#-]*[\\w@?^=%&/~+#-])?$");
        /** Domain. Example: {@code sub.test.com}. */
        public static final Pattern DOMAIN = Pattern.compile("^([a-z0-9]+(-[a-z0-9]+)*\\.)+[a-z]{2,}$");
        /** Subdomain structure. Example: {@code a.b.c}. */
        public static final Pattern SUBDOMAIN = Pattern.compile(
            "^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)*$");
        /** Canadian postal code. Example: {@code K1A 0B1}. */
        public static final Pattern CANADIAN_POSTAL = Pattern.compile("^[A-Za-z]\\d[A-Za-z] ?\\d[A-Za-z]\\d$");
        /** US SSN. Example: {@code 123-45-6789}. */
        public static final Pattern US_SSN = Pattern.compile("^\\d{3}-\\d{2}-\\d{4}$");
        /** English name. Example: {@code Ali Rezaei}. */
        public static final Pattern ENGLISH_NAME = Pattern.compile("^[A-Za-z][A-Za-z\\s'-]{1,49}$");
        /** Persian name with spaces. Example: {@code علی رضایی}. */
        public static final Pattern PERSIAN_NAME = Pattern.compile("^[\\u0600-\\u06FF\\s]{2,50}$");
        /** Birth date YYYY-MM-DD. Example: {@code 1990-05-20}. */
        public static final Pattern BIRTH_DATE = Pattern.compile(
            "^(19|20)\\d{2}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$");
        /** OTP/code 4-6 digits. Example: {@code 1234}. */
        public static final Pattern OTP_4_6 = Pattern.compile("^\\d{4,6}$");
        /** ISBN-10. Example: {@code 0306406152}. */
        public static final Pattern ISBN_10 = Pattern.compile("^\\d{9}[\\dX]$");
        /** ISBN-13. Example: {@code 9780306406157}. */
        public static final Pattern ISBN_13 = Pattern.compile("^97[89]\\d{10}$");
        /** Visa card. Example: {@code 4111111111111111}. */
        public static final Pattern VISA = Pattern.compile("^4\\d{12}(\\d{3})?$");
        /** MasterCard. Example: {@code 5111111111111111}. */
        public static final Pattern MASTERCARD = Pattern.compile("^5[1-5]\\d{14}$");
        /** American Express. Example: {@code 378282246310005}. */
        public static final Pattern AMEX = Pattern.compile("^3[47]\\d{13}$");
        /** Currency code (ISO 4217). Example: {@code USD}. */
        public static final Pattern CURRENCY_CODE = Pattern.compile("^[A-Z]{3}$");
        /** Country code (ISO 3166-1). Example: {@code IR}. */
        public static final Pattern COUNTRY_CODE = Pattern.compile("^[A-Z]{2}$");
        /** Filename safe. Example: {@code my-file.txt}. */
        public static final Pattern FILENAME = Pattern.compile("^[\\w\\-. ]{1,255}$");
        /** Discount code. Example: {@code SAVE2024}. */
        public static final Pattern DISCOUNT_CODE = Pattern.compile("^[A-Z0-9]{6,12}$");
        /** Hashtag. Example: {@code #java}. */
        public static final Pattern HASHTAG = Pattern.compile("^#[A-Za-z0-9_]+$");
        /** Mention. Example: {@code @user}. */
        public static final Pattern MENTION = Pattern.compile("^@[A-Za-z0-9_]+$");
        /** URL slug. Example: {@code my-post-title}. */
        public static final Pattern SLUG = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
        /** Persian capital city. Example: {@code تهران}. */
        public static final Pattern PERSIAN_CAPITAL = Pattern.compile("^تهران$");
        /** 6-digit OTP. Example: {@code 123456}. */
        public static final Pattern OTP_6 = Pattern.compile("^\\d{6}$");
        /** 4-digit PIN. Example: {@code 1234}. */
        public static final Pattern PIN_4 = Pattern.compile("^\\d{4}$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 4. DATE / TIME (101-120)
    // ═══════════════════════════════════════════════════════════════════

    /** Date and time patterns. */
    public static final class DateTime {
        private DateTime() { throw new AssertionError(); }

        /** Simple date. Example: {@code 2024-03-15}. */
        public static final Pattern DATE_ISO_SIMPLE = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
        /** Validated date. Example: {@code 2024-03-15}. */
        public static final Pattern DATE_VALID = Pattern.compile(
            "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$");
        /** Slash format. Example: {@code 2024/03/15}. */
        public static final Pattern DATE_SLASH = Pattern.compile("^\\d{4}/\\d{2}/\\d{2}$");
        /** DD/MM/YYYY. Example: {@code 15/03/2024}. */
        public static final Pattern DATE_DMY = Pattern.compile(
            "^(0[1-9]|[12]\\d|3[01])/(0[1-9]|1[0-2])/\\d{4}$");
        /** MM/DD/YYYY. Example: {@code 03/15/2024}. */
        public static final Pattern DATE_MDY = Pattern.compile(
            "^(0[1-9]|1[0-2])/(0[1-9]|[12]\\d|3[01])/\\d{4}$");
        /** Jalali date. Example: {@code 1403/05/22}. */
        public static final Pattern DATE_JALALI = Pattern.compile(
            "^1[34]\\d{2}[-/](0[1-9]|1[0-2])[-/](0[1-9]|[12]\\d|3[01])$");
        /** HH:MM. Example: {@code 23:59}. */
        public static final Pattern TIME_HH_MM = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");
        /** HH:MM:SS. Example: {@code 23:59:59}. */
        public static final Pattern TIME_HH_MM_SS = Pattern.compile(
            "^([01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$");
        /** 12-hour time. Example: {@code 3:30 PM}. */
        public static final Pattern TIME_12H = Pattern.compile("^(0?[1-9]|1[0-2]):[0-5]\\d\\s?[AP]M$");
        /** ISO-8601 datetime. Example: {@code 2024-03-15T10:30:00Z}. */
        public static final Pattern ISO_8601 = Pattern.compile(
            "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(Z|[+-]\\d{2}:\\d{2})?$");
        /** Date + time. Example: {@code 2024-03-15 10:30:00}. */
        public static final Pattern DATETIME = Pattern.compile(
            "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$");
        /** Year only. Example: {@code 2024}. */
        public static final Pattern YEAR_4 = Pattern.compile("^(19|20|21)\\d{2}$");
        /** Month number. Example: {@code 12}. */
        public static final Pattern MONTH_NUM = Pattern.compile("^(0?[1-9]|1[0-2])$");
        /** Day number. Example: {@code 31}. */
        public static final Pattern DAY_NUM = Pattern.compile("^(0?[1-9]|[12]\\d|3[01])$");
        /** Time range. Example: {@code 09:00-17:00}. */
        public static final Pattern TIME_RANGE = Pattern.compile(
            "^([01]\\d|2[0-3]):[0-5]\\d\\s*-\\s*([01]\\d|2[0-3]):[0-5]\\d$");
        /** Relative date. Example: {@code 3 روز پیش}. */
        public static final Pattern RELATIVE_DATE = Pattern.compile("^\\d+\\s+(روز|هفته|ماه|سال)\\s+پیش$");
        /** Month name + date. Example: {@code March 15, 2024}. */
        public static final Pattern MONTH_NAME_DATE = Pattern.compile(
            "^(January|February|March|April|May|June|July|August|September|October|November|December)" +
            "\\s+\\d{1,2},?\\s+\\d{4}$");
        /** Duration. Example: {@code 1h 30m}. */
        public static final Pattern DURATION = Pattern.compile("^(\\d+h)?\\s*(\\d+m)?\\s*(\\d+s)?$");
        /** Millisecond timestamp (13 digits). Example: {@code 1700000000000}. */
        public static final Pattern TIMESTAMP_13 = Pattern.compile("^\\d{13}$");
        /** Second timestamp (10 digits). Example: {@code 1700000000}. */
        public static final Pattern TIMESTAMP_10 = Pattern.compile("^\\d{10}$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 5. IRANIAN (121-145)
    // ═══════════════════════════════════════════════════════════════════

    /** Iran-specific validation patterns. */
    public static final class Iranian {
        private Iranian() { throw new AssertionError(); }

        /** 10-digit national code (format only). Example: {@code 0499370899}. */
        public static final Pattern NATIONAL_CODE = Pattern.compile("^(?!000)\\d{10}$");
        /** Mobile simple. Example: {@code 09123456789}. */
        public static final Pattern MOBILE = Pattern.compile("^09\\d{9}$");
        /** Mobile with optional country code. Example: {@code +989121234567}. */
        public static final Pattern MOBILE_FULL = Pattern.compile("^(\\+98|0098|98|0)?9\\d{9}$");
        /** Mobile with optional spaces/dashes. Example: {@code 0912-345-6789}. */
        public static final Pattern MOBILE_SPACED = Pattern.compile(
            "^(\\+98|0098|98|0)?[\\s-]?9\\d{2}[\\s-]?\\d{3}[\\s-]?\\d{4}$");
        /** Tehran landline. Example: {@code 02112345678}. */
        public static final Pattern TEHRAN_PHONE = Pattern.compile("^021\\d{8}$");
        /** Tehran landline with dash. Example: {@code 021-12345678}. */
        public static final Pattern TEHRAN_PHONE_DASH = Pattern.compile("^021-?\\d{8}$");
        /** All-Iran landline. Example: {@code 031-12345678}. */
        public static final Pattern LANDLINE = Pattern.compile("^0\\d{2,3}-?\\d{7,8}$");
        /** Postal code (10 digits). Example: {@code 1234567890}. */
        public static final Pattern POSTAL_10 = Pattern.compile("^\\d{10}$");
        /** Postal (no leading 0). Example: {@code 1234567890}. */
        public static final Pattern POSTAL_NO_LEADING_ZERO = Pattern.compile("^(?!0)\\d{10}$");
        /** Postal strict (no 5 repeated digits). Example: {@code 1234567890}. */
        public static final Pattern POSTAL_STRICT = Pattern.compile("^(?!0)(?!.*(\\d)\\1{4})\\d{10}$");
        /** Sheba. Example: {@code IR123456789012345678901234}. */
        public static final Pattern SHEBA = Pattern.compile("^IR\\d{24}$");
        /** Sheba with spaces. */
        public static final Pattern SHEBA_SPACED = Pattern.compile("^IR[\\d\\s]{24,30}$");
        /** 16-digit card. Example: {@code 6037991234567890}. */
        public static final Pattern CARD_16 = Pattern.compile("^\\d{16}$");
        /** Card with spaces. Example: {@code 6037 9912 3456 7890}. */
        public static final Pattern CARD_SPACED = Pattern.compile("^\\d{4}\\s?\\d{4}\\s?\\d{4}\\s?\\d{4}$");
        /** CVV2. Example: {@code 123}. */
        public static final Pattern CVV2 = Pattern.compile("^\\d{3,4}$");
        /** Card expiry MM/YY. Example: {@code 12/25}. */
        public static final Pattern CARD_EXPIRY = Pattern.compile("^(0[1-9]|1[0-2])/\\d{2}$");
        /** Economic code (14 digits). Example: {@code 12345678901234}. */
        public static final Pattern ECONOMIC_CODE = Pattern.compile("^\\d{14}$");
        /** National ID (11 digits). Example: {@code 12345678901}. */
        public static final Pattern NATIONAL_ID = Pattern.compile("^\\d{11}$");
        /** National code or ID. Example: {@code 1234567890}. */
        public static final Pattern NATIONAL_CODE_OR_ID = Pattern.compile("^\\d{10,11}$");
        /** Car plate with Persian letters. Example: {@code 12 ب 345 ی 67}. */
        public static final Pattern CAR_PLATE_IR = Pattern.compile(
            "^\\d{2}\\s?[ب-ی]\\s?\\d{3}\\s?[ب-ی]{2}\\s?\\d{2}$");
        /** Car plate (no spaces). Example: {@code 12ب345یی67}. */
        public static final Pattern CAR_PLATE_SIMPLE = Pattern.compile("^\\d{2}[ب-ی]\\d{3}[ب-ی]{2}\\d{2}$");
        /** Stock trading code. Example: {@code ABCD123456}. */
        public static final Pattern STOCK_CODE = Pattern.compile("^[A-Z0-9]{8,12}$");
        /** Insurance number. Example: {@code 1234567890}. */
        public static final Pattern INSURANCE_NUMBER = Pattern.compile("^\\d{10}$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 6. FILES & URLS (146-170)
    // ═══════════════════════════════════════════════════════════════════

    /** File path, URL, and network patterns. */
    public static final class Files {
        private Files() { throw new AssertionError(); }

        /** Unix simple path. Example: {@code /home/user}. */
        public static final Pattern UNIX_PATH_SIMPLE = Pattern.compile("^(/[^/]+)+$");
        /** Unix full path. Example: {@code /home/user/file.txt}. */
        public static final Pattern UNIX_PATH = Pattern.compile("^/([\\w-]+/)*[\\w-]*$");
        /** Windows path. Example: {@code C:\Users\a.txt}. */
        public static final Pattern WINDOWS_PATH = Pattern.compile(
            "^[A-Za-z]:\\\\(?:[^\\\\/:*?\"<>|\\r\\n]+\\\\)*[^\\\\/:*?\"<>|\\r\\n]*$");
        /** Filename without separators. Example: {@code myfile.txt}. */
        public static final Pattern FILENAME_SAFE = Pattern.compile("^[^/\\\\:*?\"<>|]+$");
        /** Limited filename. Example: {@code my-file.txt}. */
        public static final Pattern FILENAME_LIMITED = Pattern.compile("^[\\w\\-. ]{1,255}$");
        /** .txt extension. Example: {@code a.txt}. */
        public static final Pattern EXT_TXT = Pattern.compile("\\.txt$");
        /** Image extension. Example: {@code a.jpg}. */
        public static final Pattern EXT_IMAGE = Pattern.compile("\\.(jpg|jpeg|png|gif|bmp|webp)$");
        /** Video extension. Example: {@code a.mp4}. */
        public static final Pattern EXT_VIDEO = Pattern.compile("\\.(mp4|avi|mkv|mov|wmv)$");
        /** Audio extension. Example: {@code a.mp3}. */
        public static final Pattern EXT_AUDIO = Pattern.compile("\\.(mp3|wav|flac|aac|ogg)$");
        /** Document extension. Example: {@code a.pdf}. */
        public static final Pattern EXT_DOCUMENT = Pattern.compile(
            "\\.(pdf|doc|docx|xls|xlsx|ppt|pptx)$");
        /** Archive extension. Example: {@code a.zip}. */
        public static final Pattern EXT_ARCHIVE = Pattern.compile("\\.(zip|rar|7z|tar|gz)$");
        /** Any extension. Example: {@code a.pdf}. */
        public static final Pattern ANY_EXTENSION = Pattern.compile("^.+\\.[a-zA-Z0-9]+$");
        /** HTTP(S) URL. Example: {@code https://a.com}. */
        public static final Pattern URL_HTTP = Pattern.compile("^https?://.+$");
        /** URL with port. Example: {@code http://a.com:8080/x}. */
        public static final Pattern URL_WITH_PORT = Pattern.compile("^https?://[^:/]+(:\\d+)?(/.*)?$");
        /** FTP URL. Example: {@code ftp://a.com}. */
        public static final Pattern URL_FTP = Pattern.compile("^ftp://.+$");
        /** URL with query. Example: {@code http://a.com?x=1}. */
        public static final Pattern URL_WITH_QUERY = Pattern.compile(
            "^https?://[^?]+\\?([^=]+=[^&]*&?)+$");
        /** URL hash fragment. Example: {@code http://a.com#sec}. */
        public static final Pattern URL_HASH = Pattern.compile("#[^#]*$");
        /** mailto link. Example: {@code mailto:a@b.com}. */
        public static final Pattern URL_MAILTO = Pattern.compile("^mailto:.+@.+$");
        /** SSH URL. Example: {@code ssh://a.com}. */
        public static final Pattern URL_SSH = Pattern.compile("^ssh://.+$");
        /** .com domain. Example: {@code google.com}. */
        public static final Pattern DOMAIN_COM = Pattern.compile("\\.com$");
        /** .ir domain. Example: {@code test.ir}. */
        public static final Pattern DOMAIN_IR = Pattern.compile("\\.ir$");
        /** IP:Port. Example: {@code 192.168.1.1:80}. */
        public static final Pattern IP_PORT = Pattern.compile("^\\d{1,3}(\\.\\d{1,3}){3}:\\d{1,5}$");
        /** Simple IPv6. Example: {@code 2001:db8::1}. */
        public static final Pattern IPV6_SIMPLE = Pattern.compile(
            "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$");
        /** MAC address. Example: {@code 00:11:22:33:44:55}. */
        public static final Pattern MAC_ADDRESS = Pattern.compile(
            "^([0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 7. MARKUP (HTML / XML / JSON) (171-190)
    // ═══════════════════════════════════════════════════════════════════

    /** HTML / XML / JSON patterns (basic; use a parser for anything serious). */
    public static final class Markup {
        private Markup() { throw new AssertionError(); }

        /** Any HTML tag. Example: {@code <div>}. */
        public static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
        /** Open tag. Example: {@code <div>}. */
        public static final Pattern HTML_OPEN_TAG = Pattern.compile("<\\w+>");
        /** Close tag. Example: {@code </div>}. */
        public static final Pattern HTML_CLOSE_TAG = Pattern.compile("</\\w+>");
        /** Tag with attributes. Example: {@code <a href="x">}. */
        public static final Pattern HTML_TAG_WITH_ATTRS = Pattern.compile(
            "<\\w+(\\s+\\w+=\"[^\"]*\")*\\s*/?>");
        /** Strip-all-tags fragment. Example: {@code </p>}. */
        public static final Pattern HTML_STRIP_TAGS = Pattern.compile("<[^>]*>");
        /** href value. Example: {@code href="x.com"}. */
        public static final Pattern HTML_HREF = Pattern.compile("href=\"([^\"]*)\"");
        /** Anchor text. Example: {@code <a>click</a>}. */
        public static final Pattern HTML_LINK_TEXT = Pattern.compile("<a[^>]*>(.*?)</a>");
        /** Image src. Example: {@code <img src="a.jpg">}. */
        public static final Pattern HTML_IMG_SRC = Pattern.compile("<img[^>]*src=\"([^\"]*)\"[^>]*>");
        /** script block. */
        public static final Pattern HTML_SCRIPT = Pattern.compile("<script[^>]*>[\\s\\S]*?</script>");
        /** style block. */
        public static final Pattern HTML_STYLE = Pattern.compile("<style[^>]*>[\\s\\S]*?</style>");
        /** HTML comment. Example: {@code <!-- x -->}. */
        public static final Pattern HTML_COMMENT = Pattern.compile("<!--[\\s\\S]*?-->");
        /** XML declaration. */
        public static final Pattern XML_DECLARATION = Pattern.compile("<\\?xml[^>]*\\?>");
        /** CDATA block. */
        public static final Pattern XML_CDATA = Pattern.compile("<!\\[CDATA\\[[\\s\\S]*?\\]\\]>");
        /** JSON string. */
        public static final Pattern JSON_STRING = Pattern.compile("\"(?:[^\"\\\\]|\\\\.)*\"");
        /** JSON number. */
        public static final Pattern JSON_NUMBER = Pattern.compile("-?\\d+(\\.\\d+)?([eE][+-]?\\d+)?");
        /** JSON key. Example: {@code "name":}. */
        public static final Pattern JSON_KEY = Pattern.compile("\"(?:[^\"\\\\]|\\\\.)*\"\\s*:");
        /** JSON boolean. */
        public static final Pattern JSON_BOOLEAN = Pattern.compile("\\b(true|false)\\b");
        /** JSON null. */
        public static final Pattern JSON_NULL = Pattern.compile("\\bnull\\b");
        /** JSON flat array. Example: {@code [1,2,3]}. */
        public static final Pattern JSON_ARRAY = Pattern.compile("\\[[^\\[\\]]*\\]");
        /** JSON flat object. Example: {@code {"a":1}}. */
        public static final Pattern JSON_OBJECT = Pattern.compile("\\{[^{}]*\\}");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 8. LOGS (191-210)
    // ═══════════════════════════════════════════════════════════════════

    /** Log parsing patterns. */
    public static final class Logs {
        private Logs() { throw new AssertionError(); }

        /** IP at start of log line. */
        public static final Pattern LOG_IP_PREFIX = Pattern.compile("^\\d{1,3}(\\.\\d{1,3}){3}");
        /** Log timestamp. Example: {@code [2024-03-15 10:30:00]}. */
        public static final Pattern LOG_TIMESTAMP = Pattern.compile(
            "\\[\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\]");
        /** Log level. */
        public static final Pattern LOG_LEVEL = Pattern.compile("\\b(DEBUG|INFO|WARN|ERROR|FATAL)\\b");
        /** HTTP method. */
        public static final Pattern HTTP_METHOD = Pattern.compile("\\b(GET|POST|PUT|DELETE|PATCH)\\b");
        /** HTTP status. Example: {@code 404}. */
        public static final Pattern HTTP_STATUS = Pattern.compile("\\b([1-5]\\d{2})\\b");
        /** Quoted user agent. */
        public static final Pattern USER_AGENT = Pattern.compile("\"([^\"]*)\"\\s*$");
        /** URL in log. */
        public static final Pattern LOG_URL = Pattern.compile("(GET|POST)\\s+(\\S+)");
        /** JSON embedded in log. */
        public static final Pattern LOG_JSON = Pattern.compile("\\{.*\\}");
        /** Exception class name. */
        public static final Pattern EXCEPTION_NAME = Pattern.compile("\\b\\w+Exception\\b");
        /** Stack trace line. */
        public static final Pattern STACK_TRACE = Pattern.compile("\\bat [\\w.$]+\\([\\w.]+:\\d+\\)");
        /** CVE identifier. Example: {@code CVE-2024-12345}. */
        public static final Pattern CVE = Pattern.compile("CVE-\\d{4}-\\d{4,}");
        /** UUID. Example: {@code 550e8400-e29b-41d4-a716-446655440000}. */
        public static final Pattern UUID = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$");
        /** MD5 hash. */
        public static final Pattern MD5_HASH = Pattern.compile("^[a-f0-9]{32}$");
        /** SHA1 hash. */
        public static final Pattern SHA1_HASH = Pattern.compile("^[a-f0-9]{40}$");
        /** SHA256 hash. */
        public static final Pattern SHA256_HASH = Pattern.compile("^[a-f0-9]{64}$");
        /** SHA512 hash. */
        public static final Pattern SHA512_HASH = Pattern.compile("^[a-f0-9]{128}$");
        /** Base64. Example: {@code SGVsbG8=}. */
        public static final Pattern BASE64 = Pattern.compile("^[A-Za-z0-9+/]*={0,2}$");
        /** Hex string. Example: {@code deadbeef}. */
        public static final Pattern HEX_STRING = Pattern.compile("^[0-9a-fA-F]+$");
        /** Blank line (whitespace only). */
        public static final Pattern EMPTY_LINE = Pattern.compile("^\\s*$");
        /** Simple sentence ending with . ! ?. */
        public static final Pattern SENTENCE = Pattern.compile("^[A-Z][^.!?]*[.!?]$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 9. CODE (211-235)
    // ═══════════════════════════════════════════════════════════════════

    /** Source code tokenizing patterns. */
    public static final class Code {
        private Code() { throw new AssertionError(); }

        /** Java identifier. Example: {@code myVar_1}. */
        public static final Pattern JAVA_IDENTIFIER = Pattern.compile("^[a-zA-Z_$][a-zA-Z0-9_$]*$");
        /** Class name (UpperCamelCase). Example: {@code MyClass}. */
        public static final Pattern CLASS_NAME = Pattern.compile("^[A-Z][a-zA-Z0-9]*$");
        /** Method name (lowerCamelCase). Example: {@code getUser}. */
        public static final Pattern METHOD_NAME = Pattern.compile("^[a-z][a-zA-Z0-9]*$");
        /** Constant name (UPPER_SNAKE). Example: {@code MAX_SIZE}. */
        public static final Pattern CONSTANT_NAME = Pattern.compile("^[A-Z][A-Z0-9_]*$");
        /** import statement. */
        public static final Pattern JAVA_IMPORT = Pattern.compile("^import\\s+[\\w.]+;?$");
        /** package statement. */
        public static final Pattern JAVA_PACKAGE = Pattern.compile("^package\\s+[\\w.]+;?$");
        /** Class declaration. */
        public static final Pattern CLASS_DEFINITION = Pattern.compile("\\bclass\\s+(\\w+)");
        /** Method declaration. */
        public static final Pattern METHOD_DEFINITION = Pattern.compile(
            "\\b(public|private|protected)?\\s*(static\\s+)?\\w+\\s+(\\w+)\\s*\\(");
        /** Line comment. */
        public static final Pattern LINE_COMMENT = Pattern.compile("//.*$");
        /** Block comment. */
        public static final Pattern BLOCK_COMMENT = Pattern.compile("/\\*[\\s\\S]*?\\*/");
        /** Single-quoted string. */
        public static final Pattern SINGLE_QUOTE_STRING = Pattern.compile("'([^'\\\\]|\\\\.)*'");
        /** Double-quoted string. */
        public static final Pattern DOUBLE_QUOTE_STRING = Pattern.compile("\"([^\"\\\\]|\\\\.)*\"");
        /** Numeric literal in code. */
        public static final Pattern NUMBER_IN_CODE = Pattern.compile("\\b\\d+(\\.\\d+)?([eE][+-]?\\d+)?\\b");
        /** Java annotation. */
        public static final Pattern ANNOTATION = Pattern.compile("@\\w+(\\([^)]*\\))?");
        /** Generic type. */
        public static final Pattern GENERIC_TYPE = Pattern.compile("<[A-Z]\\w*(,\\s*[A-Z]\\w*)*>");
        /** Lambda. */
        public static final Pattern LAMBDA = Pattern.compile("\\([^)]*\\)\\s*->\\s*.+");
        /** Ternary expression. */
        public static final Pattern TERNARY = Pattern.compile("\\?[^:]+:");
        /** SQL SELECT. */
        public static final Pattern SQL_SELECT = Pattern.compile("(?i)^\\s*SELECT\\s+.+\\s+FROM\\s+");
        /** SQL INSERT. */
        public static final Pattern SQL_INSERT = Pattern.compile("(?i)^\\s*INSERT\\s+INTO\\s+");
        /** SQL UPDATE. */
        public static final Pattern SQL_UPDATE = Pattern.compile("(?i)^\\s*UPDATE\\s+\\w+\\s+SET\\s+");
        /** SQL DELETE. */
        public static final Pattern SQL_DELETE = Pattern.compile("(?i)^\\s*DELETE\\s+FROM\\s+");
        /** SQL table name after FROM/JOIN. */
        public static final Pattern SQL_TABLE_NAME = Pattern.compile("(?:FROM|JOIN)\\s+(\\w+)");
        /** XML/HTML tag name. */
        public static final Pattern XML_TAG_NAME = Pattern.compile("</?[a-zA-Z_][\\w.-]*");
        /** CSS class selector. */
        public static final Pattern CSS_CLASS = Pattern.compile("\\.[\\w-]+\\s*\\{");
        /** CSS id selector. */
        public static final Pattern CSS_ID = Pattern.compile("#[\\w-]+\\s*\\{");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 10. LOOKAROUND / BACKREFERENCE (236-265)
    // ═══════════════════════════════════════════════════════════════════

    /** Zero-width assertion and backreference patterns. */
    public static final class Lookaround {
        private Lookaround() { throw new AssertionError(); }

        /** Has at least one digit. */
        public static final Pattern HAS_DIGIT = Pattern.compile("^(?=.*\\d).+$");
        /** Has at least one uppercase letter. */
        public static final Pattern HAS_UPPERCASE = Pattern.compile("^(?=.*[A-Z]).+$");
        /** Has at least one symbol. */
        public static final Pattern HAS_SYMBOL = Pattern.compile("^(?=.*[!@#$%^&*]).+$");
        /** No whitespace anywhere. */
        public static final Pattern NO_WHITESPACE = Pattern.compile("^(?!.*\\s).+$");
        /** No char repeated 3+ times. */
        public static final Pattern NO_TRIPLE_CHAR = Pattern.compile("^(?!.*(.)\\1{2}).+$");
        /** Not prefixed with "admin". */
        public static final Pattern NOT_ADMIN = Pattern.compile("^(?!admin).+$");
        /** Not a reserved word. */
        public static final Pattern NOT_RESERVED_WORD = Pattern.compile(
            "^(?!(admin|root|test|guest)$).+$");
        /** Not ending with .exe. */
        public static final Pattern NOT_EXE = Pattern.compile("^(?!.*\\.exe$).+$");
        /** Digits after {@code $}. Example: in {@code $100} → {@code 100}. */
        public static final Pattern AFTER_DOLLAR = Pattern.compile("(?<=\\$)\\d+");
        /** Digits after pound sign. */
        public static final Pattern AFTER_POUND = Pattern.compile("(?<=\u00A3)\\d+");
        /** Word after {@code @}. */
        public static final Pattern AFTER_AT = Pattern.compile("(?<=@)\\w+");
        /** Word after {@code #}. */
        public static final Pattern AFTER_HASH = Pattern.compile("(?<=#)\\w+");
        /** Char before dot. */
        public static final Pattern BEFORE_DOT = Pattern.compile(".(?=\\.)");
        /** Word before colon. */
        public static final Pattern BEFORE_COLON = Pattern.compile("\\w+(?=:)");
        /** Char repeated 3 times. */
        public static final Pattern CHAR_3_REPEATED = Pattern.compile("(.)\\1{2}");
        /** Char repeated 4 times. */
        public static final Pattern CHAR_4_REPEATED = Pattern.compile("(.)\\1{3}");
        /** Duplicate word. Example: {@code hello hello}. */
        public static final Pattern DUPLICATE_WORD = Pattern.compile("\\b(\\w+)\\s+\\1\\b");
        /** 3-char palindrome. */
        public static final Pattern PALINDROME_3 = Pattern.compile("^(\\w)\\w?\\1$");
        /** 5-char palindrome. */
        public static final Pattern PALINDROME_5 = Pattern.compile("^(\\w)(\\w)\\w?\\2\\1$");
        /** Word with a repeated letter. */
        public static final Pattern REPEATED_LETTER_IN_WORD = Pattern.compile("\\b\\w*(\\w)\\1\\w*\\b");
        /** Last char before end. */
        public static final Pattern LAST_CHAR_BEFORE_END = Pattern.compile("\\w(?=$)");
        /** No 3 repeated digits. */
        public static final Pattern NO_TRIPLE_DIGIT = Pattern.compile("^(?!.*(\\d)\\1{2}).+$");
        /** 5-digit zip not starting with 0000. */
        public static final Pattern ZIP_NO_LEADING_0000 = Pattern.compile("^(?!0000)\\d{5}$");
        /** Not starting with www. */
        public static final Pattern NOT_WWW = Pattern.compile("^(?!www\\.).+$");
        /** Not Feb 30/31. */
        public static final Pattern NO_INVALID_FEB = Pattern.compile("^(?!.*02-30)(?!.*02-31).+$");
        /** Positive integer without leading zero. */
        public static final Pattern NO_LEADING_ZERO = Pattern.compile("^(?!0)\\d+$");
        /** Any number not starting with zero. */
        public static final Pattern NUMBER_NO_LEADING_ZERO = Pattern.compile("^(?!0)\\d+$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 11. SECURITY (266-290)
    // ═══════════════════════════════════════════════════════════════════

    /** Security and token patterns. */
    public static final class Security {
        private Security() { throw new AssertionError(); }

        /** Captcha 4-digit. */
        public static final Pattern CAPTCHA_4 = Pattern.compile("^\\d{4}$");
        /** Password has uppercase. */
        public static final Pattern PASSWORD_HAS_UPPER = Pattern.compile("^(?=.*[A-Z]).+$");
        /** No common sequence. */
        public static final Pattern NO_SEQUENCE = Pattern.compile("^(?!.*(?:123|abc|qwe)).+$");
        /** No 4-digit year. */
        public static final Pattern NO_YEAR = Pattern.compile("^(?!.*\\d{4}).+$");
        /** Strong password 12+ with symbol. */
        public static final Pattern PASSWORD_STRONG_12 = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w]).{12,}$");
        /** JWT token. */
        public static final Pattern JWT = Pattern.compile(
            "^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$");
        /** 32-char API key. */
        public static final Pattern API_KEY_32 = Pattern.compile("^[A-Za-z0-9]{32}$");
        /** Bearer token. */
        public static final Pattern BEARER_TOKEN = Pattern.compile(
            "^Bearer\\s+[\\w-]+\\.?[\\w-]*\\.?[\\w-]*$");
        /** Basic auth header. */
        public static final Pattern BASIC_AUTH = Pattern.compile("^Basic\\s+[A-Za-z0-9+/=]+$");
        /** CSRF token. */
        public static final Pattern CSRF_TOKEN = Pattern.compile("^[a-f0-9]{32,64}$");
        /** Hex color. Example: {@code #FF0000}. */
        public static final Pattern HEX_COLOR = Pattern.compile("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$");
        /** RGB color. */
        public static final Pattern RGB_COLOR = Pattern.compile(
            "^rgb\\(\\s*\\d{1,3}\\s*,\\s*\\d{1,3}\\s*,\\s*\\d{1,3}\\s*\\)$");
        /** RGBA color. */
        public static final Pattern RGBA_COLOR = Pattern.compile(
            "^rgba\\(\\s*\\d{1,3}\\s*,\\s*\\d{1,3}\\s*,\\s*\\d{1,3}\\s*,\\s*(0|1|0?\\.\\d+)\\s*\\)$");
        /** HSL color. */
        public static final Pattern HSL_COLOR = Pattern.compile(
            "^hsl\\(\\s*\\d{1,3}\\s*,\\s*\\d{1,3}%\\s*,\\s*\\d{1,3}%\\s*\\)$");
        /** URL slug (duplicate location for grouping). */
        public static final Pattern SLUG = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
        /** UUID v4. */
        public static final Pattern UUID_V4 = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");
        /** MD5 hash. */
        public static final Pattern MD5 = Pattern.compile("^[a-f0-9]{32}$");
        /** SHA-256 hash. */
        public static final Pattern SHA256 = Pattern.compile("^[a-f0-9]{64}$");
        /** Strict Base64. */
        public static final Pattern BASE64_STRICT = Pattern.compile(
            "^(?:[A-Za-z0-9+/]{4})*(?:[A-Za-z0-9+/]{2}==|[A-Za-z0-9+/]{3}=)?$");
        /** WhatsApp number. */
        public static final Pattern WHATSAPP = Pattern.compile("^\\+?\\d{10,15}$");
        /** Telegram username. */
        public static final Pattern TELEGRAM_USERNAME = Pattern.compile("^@?[A-Za-z0-9_]{5,32}$");
        /** Bitcoin address (basic). */
        public static final Pattern BITCOIN_ADDRESS = Pattern.compile(
            "^[13][a-km-zA-HJ-NP-Z1-9]{25,34}$");
    }

    // ═══════════════════════════════════════════════════════════════════
    // 12. DAILY (291-300)
    // ═══════════════════════════════════════════════════════════════════

    /** Common everyday patterns. */
    public static final class Daily {
        private Daily() { throw new AssertionError(); }

        /** Hashtag in text. */
        public static final Pattern HASHTAG_IN_TEXT = Pattern.compile("#[A-Za-z0-9_]+");
        /** Mention in text. */
        public static final Pattern MENTION_IN_TEXT = Pattern.compile("@[A-Za-z0-9_]+");
        /** Single emoji. */
        public static final Pattern EMOJI_CHAR = Pattern.compile(
            "[\\uD800-\\uDBFF][\\uDC00-\\uDFFF]");
        /** Simple time HH:MM. */
        public static final Pattern TIME_SIMPLE = Pattern.compile("\\d{1,2}:\\d{2}");
        /** Dollar price. Example: {@code $99.99}. */
        public static final Pattern DOLLAR_PRICE = Pattern.compile("\\$\\d+(\\.\\d{2})?");
        /** Percent value. */
        public static final Pattern PERCENT_VALUE = Pattern.compile("\\d+(\\.\\d+)?%");
        /** Country code prefix. Example: {@code +98}. */
        public static final Pattern COUNTRY_CODE_PREFIX = Pattern.compile("\\+\\d{1,3}");
        /** Sentence ending with dot. */
        public static final Pattern SENTENCE_ENDING_DOT = Pattern.compile("^[^.]*\\.$");
        /** Question. */
        public static final Pattern QUESTION = Pattern.compile("^.+\\?$");
        /** Exclamation. */
        public static final Pattern EXCLAMATION = Pattern.compile("^.+!$");
    }
}
```

</div>


---

## 🧪 نمونهٔ استفاده

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
import static com.example.util.regex.RegexPatterns.*;
import static com.example.util.regex.RegexPatterns.Users.*;

public class Demo {
    public static void main(String[] args) {
        // موبایل با ارقام فارسی
        String input = "۰۹۱۲۳۴۵۶۷۸۹";
        String normalized = normalizeDigits(input);
        System.out.println(matches(IRAN_MOBILE, normalized));  // true

        // کد ملی با چک‌سام
        System.out.println(isValidNationalCode("0499370899"));  // true
        System.out.println(isValidNationalCode("1234567890"));  // false

        // ایمیل
        System.out.println(matches(EMAIL_PRACTICAL, "ali@test.com"));  // true

        // رمز قوی
        System.out.println(matches(PASSWORD_STRONG, "Pa$$1234"));  // true

        // استخراج اعداد بعد از $
        var m = Numbers.DIGIT.matcher("..."); // etc
    }
}
```

</div>


---

## 📋 نکات نگهداری این کلاس

| نکته               | توضیح                                                                     |
|--------------------|---------------------------------------------------------------------------|
| **Static final**   | همه `Pattern` ها یک‌بار کامپایل می‌شن — thread-safe                       |
| **Nested classes** | `import static RegexPatterns.Users.*` برای دسترسی سریع                    |
| **Helper methods** | `matches()`, `safeStrip()`, `normalizeDigits()`, `isValidNationalCode()`  |
| **JavaDoc**        | هر الگو یک example دارد — با IDE hover ببین                               |
| **UTF-8**          | فایل را UTF-8 ذخیره کن (برای `تهران` و Persian literals)                  |
| **`\u` escapes**   | در String دوبل بک‌اسلش (`\\u0600`) تا با unicode escape کامپایلر قاطی نشه |

---

## ⚠️ محدودیت‌هایی که باید بدونی

1. **`isValidNationalCode`** چک‌سام کامل داره ولی **`isValidSheba`** نه — برای شبا باید `mod 97` حساب کنی (الگوریتم ISO 13616)
2. **HTML/XML/JSON** این الگوها فقط **basic** هستن — برای کار واقعی از `Jsoup`، `Jackson` و ... استفاده کن
3. **`EMAIL_STRICT`** نزدیک به RFC ولی نه کاملاً — برای ۹۹٪ کاربرد کافیه
4. **الگوهای `find()`** (مثل `Logs.LOG_IP_PREFIX`) anchor ندارن — با `find()` استفاده کن نه `matches()`

---

اگه بخوای، می‌تونم:
- ✅ **تست JUnit** براش بنویسم (همه ۳۰۰ الگو)
- ✅ بخش‌هاش رو **چند کلاس جدا** کنم (`NumberPatterns`, `IranPatterns`, ...)
- ✅ **`Validator` کلاس سطح بالا** با API fluent براش بسازم

بگو کدوم رو می‌خوای! 🚀

</div>



<!-- SOURCE: ch1.md -->
# File: ch1.md

# File: /pragraming/javaCore/RegularExpression/ch1.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

باشه، بیا این موضوع رو **کاملاً از صفر و بدون اصطلاحات پیچیده** یاد بگیریم. فعلاً اصلاً به جدول نگاه نکن.

## **۱. Regex قراره چی کار کنه؟**

فرض کن این متن رو داریم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
String text = "<a><b><c>";
```

</div>


ما می‌خوای با Regex قسمت‌هایی رو که بین `<` و `>` هستند پیدا کنیم.

مثلاً:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<a>
<b>
<c>
```

</div>


اما Regex ما اینه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<.+>
```

</div>


بیا ببینیم چرا این سه حالت نتیجه‌های متفاوتی می‌دن.

## **۲. اول Greedy (حریص) رو یاد بگیر**

این Regex رو ببین:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<.+>
```

</div>


معنی اجزاش:

| علامت | معنی                        |
| ----- | --------------------------- |
| `<`   | دقیقاً یک علامت `<` پیدا کن |
| `.`   | هر کاراکتری                 |
| `+`   | حداقل یک کاراکتر            |
| `>`   | دقیقاً یک علامت `>`         |

حالا Java سعی می‌کنه این الگو رو در متن پیدا کنه.

## **متن ما**

`<a><b><c>`

Greedy می‌خواهد تا جای ممکن از متن را بگیرد.

وقتی به اولین `<` می‌رسه، شروع می‌کنه به گرفتن کاراکترها.

اول ممکنه این رو در نظر بگیریم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<a>
```

</div>


اما Greedy می‌گه:

> چرا همین‌جا متوقف بشم؟ هنوز `<b><c>` هم وجود داره!

پس تا آخر متن پیش می‌ره و آخرین `>` رو انتخاب می‌کنه.

نتیجه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<a><b><c>
```

</div>


یعنی **Greedy سعی می‌کنه بزرگ‌ترین Match ممکن رو پیدا کنه.**

## **۳. Lazy (تنبل) دقیقاً برعکس عمل می‌کنه**

حالا فقط یک `?` اضافه می‌کنیم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<.+?>
```

</div>


تفاوت این دو فقط همین علامت `?` هست.

Lazy می‌گه:

> من نمی‌خوام بیشتر از چیزی که لازم دارم کاراکتر بگیرم. همین که الگو کامل شد، متوقف می‌شم.

از اول متن شروع می‌کنه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<a><b><c>
```

</div>


به اولین `>` که می‌رسه، الگو کامل شده:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<a>
```

</div>


پس متوقف می‌شه.

بعد جستجو از ادامه متن:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<b><c>
```

</div>


Match دوم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<b>
```

</div>


و بعد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<c>
```

</div>


نتیجه نهایی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<a>
<b>
<c>
```

</div>


## **تفاوت اصلی**

Greedy → تا جای ممکن می‌گیرد.

Lazy → به محض اینکه بتواند Match شود، متوقف می‌شود.

## **۴. حالا Possessive (بدون عقب‌گرد)**

این قسمت رو فعلاً فقط با یک مثال یاد بگیر.

فرض کن Regex ما اینه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<.++>
```

</div>


این Regex از دو قسمت تشکیل شده:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<.++>
```

</div>


- `<` علامت شروع رو پیدا می‌کنه.
- `.++` یعنی یک یا چند کاراکتر را بگیر، اما **دیگه از کاراکترهایی که گرفتی عقب‌نشینی نکن**.
- `>` باید در انتها Match بشه.

در حالت Greedy، اگر الگو موفق نشه، Regex می‌تونه بعضی از کاراکترهایی رو که گرفته پس بده (به این می‌گیم Backtracking).

اما Possessive می‌گه:

> هرچی گرفتم، دیگه پس نمی‌دم!

به همین دلیل در این مثال کل متن رو می‌گیره و عقب نمی‌ره.

## **۵. با یک مثال ساده‌تر، Greedy و Lazy رو مقایسه کنیم**

این مثال از همه مهم‌تره.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
String text = "12345";
```

</div>


Regex:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
\d+
```

</div>


خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
12345
```

</div>


چون Greedy هست، تمام اعداد رو می‌گیره.

حالا:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
\d+?
```

</div>


اگر با `Matcher.find()` اجراش کنیم، خروجی تقریباً این می‌شه:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
1
2
3
4
5
```

</div>


چرا؟ چون Lazy سعی می‌کنه کمترین تعداد ممکن رو بگیره؛ اینجا هر بار فقط یک رقم.

## **۶. مثال واقعی Java (این قسمت مهمه)**

فرض کن یک متن HTML داریم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
String html = "<b>سلام</b> و <b>خداحافظ</b>";
```

</div>


می‌خوای فقط متن داخل تگ `b` رو استخراج کنی.

### **روش اول: Greedy**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
Pattern pattern = Pattern.compile("<b>(.*)</b>");
Matcher matcher = pattern.matcher(html);

while (matcher.find()) {
    System.out.println(matcher.group(1));
}
```

</div>


خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
سلام</b> و <b>خداحافظ
```

</div>


چرا؟

`.*` حریص هست. تا آخر متن می‌ره و آخرین `</b>` رو پیدا می‌کنه. در نتیجه دو تگ `b` رو به هم وصل می‌کنه و یک Match بزرگ تحویل می‌ده.

### **روش دوم: Lazy**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
Pattern pattern = Pattern.compile("<b>(.*?)</b>");
Matcher matcher = pattern.matcher(html);

while (matcher.find()) {
    System.out.println(matcher.group(1));
}
```

</div>


خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
سلام
خداحافظ
```

</div>


اینجا `.*?` به محض اینکه به اولین `</b>` می‌رسه متوقف می‌شه.

## **۷. فقط این رو فعلاً حفظ کن**

## **خلاصه سه حالت**

**Greedy**

بیشترین مقدار ممکن

**Lazy**

کمترین مقدار لازم

**Possessive**

گرفتن و پس ندادن

| حالت       | علامت | رفتار                                               |
| ---------- | ----- | --------------------------------------------------- |
| Greedy     | `+`   | حداکثر رو می‌گیره، اگر لازم باشه عقب می‌ره          |
| Lazy       | `+?`  | ابتدا حداقل رو می‌گیره و در صورت نیاز بیشتر می‌گیره |
| Possessive | `++`  | حداکثر رو می‌گیره و دیگه عقب نمی‌ره                 |

### **یک جمله برای مصاحبه**

> Greedy تا حد امکان Match می‌کند و در صورت نیاز Backtracking انجام می‌دهد. Lazy کمترین Match ممکن را انتخاب می‌کند و در صورت نیاز گسترش می‌دهد. Possessive مثل Greedy عمل می‌کند، اما Backtracking ندارد.

اگر بخوای، در مرحله بعد می‌تونم با **۵ تمرین خیلی ساده و خروجی هر Regex** کاری کنم که این سه حالت کاملاً برات جا بیفته.
</div>



<!-- SOURCE: ch2.md -->
# File: ch2.md

# File: /pragraming/javaCore/RegularExpression/ch2.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

عالیه 👌 این ۵ تمرین رو از خیلی ساده به کمی چالشی می‌چینیم. **فعلاً جواب‌ها رو نگاه نکن؛ خودت حدس بزن هر Regex چه خروجی‌ای می‌ده.** بعد جواب هر سؤال رو باز کن و با توضیح مقایسه کن.

# **تمرین ۱ — Greedy**

فرض کن این کد رو داریم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
String text = "12345";

Pattern pattern = Pattern.compile("\\d+");
Matcher matcher = pattern.matcher(text);

while (matcher.find()) {
    System.out.println(matcher.group());
}
```

</div>


❓ سؤال

به نظرت خروجی کد چی می‌شه؟

آیا ۵ عدد جدا چاپ می‌شوند یا کل عدد یک‌جا؟

مشاهده جواب

خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
12345
```

</div>


**چرا؟** `\d+` یعنی یک یا چند رقم. چون `+` به‌صورت Greedy است، همه رقم‌های متوالی را در یک Match می‌گیرد.

# **تمرین ۲ — Lazy**

این بار فقط یک `?` اضافه شده:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
String text = "12345";

Pattern pattern = Pattern.compile("\\d+?");
Matcher matcher = pattern.matcher(text);

while (matcher.find()) {
    System.out.println(matcher.group());
}
```

</div>


❓ سؤال

این بار چند Match داریم؟

آیا خروجی مثل تمرین قبلی است؟

مشاهده جواب

خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
1
2
3
4
5
```

</div>


**چرا؟** `\d+?` ابتدا کمترین تعداد رقم را می‌گیرد که یک رقم است. بعد `find()` جستجو را از ادامه متن انجام می‌دهد.

# **تمرین ۳ — تفاوت Greedy و Lazy در تگ**

متن:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
String text = "<a><b><c>";
```

</div>


Regex:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
Pattern pattern = Pattern.compile("<.+>");
Matcher matcher = pattern.matcher(text);

while (matcher.find()) {
    System.out.println(matcher.group());
}
```

</div>


❓ سؤال

چند بار چاپ می‌شود؟

یک بار کل متن یا سه بار هر تگ جداگانه؟

مشاهده جواب

خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<a><b><c>
```

</div>


**چرا؟** چون `.+` حریص است. اولین `<` را پیدا می‌کند، تا آخر متن پیش می‌رود و با آخرین `>` تطبیق را کامل می‌کند.

# **تمرین ۴ — Lazy در تگ‌ها**

همان متن قبلی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
String text = "<a><b><c>";
```

</div>


اما این بار Regex:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
Pattern pattern = Pattern.compile("<.+?>");
Matcher matcher = pattern.matcher(text);

while (matcher.find()) {
    System.out.println(matcher.group());
}
```

</div>


❓ سؤال

چرا این Regex با تمرین ۳ متفاوت است، در حالی که فقط یک `?` اضافه شده؟

مشاهده جواب

خروجی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
<a>
<b>
<c>
```

</div>


**چرا؟** `.+?` از اولین `<` شروع می‌کند و به محض اینکه اولین `>` را پیدا کرد، Match را تمام می‌کند. سپس `find()` از ادامه متن جستجو می‌کند.

# **تمرین ۵ — Possessive (مهم‌ترین تمرین)**

اینجا یک مثال می‌بینیم که تفاوت واقعی Possessive با Greedy مشخص می‌شود.

متن:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
String text = "123abc";
```

</div>


### **Regex اول — Greedy**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
Pattern pattern = Pattern.compile("\\d+\\d");
Matcher matcher = pattern.matcher(text);

System.out.println(matcher.find());
```

</div>


**خروجی:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
true
```

</div>


**چرا؟**

`\d+` ابتدا تمام ارقام `123` را می‌گیرد. اما Regex هنوز یک `\d` دیگر لازم دارد.

Greedy می‌تواند Backtracking کند؛ یعنی یک رقم را پس بدهد تا `\d` آخر آن را مصرف کند.

در نتیجه Match پیدا می‌شود: `12` به‌عنوان `\d+` و `3` به‌عنوان `\d` آخر.

### **Regex دوم — Possessive**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
Pattern pattern = Pattern.compile("\\d++\\d");
Matcher matcher = pattern.matcher(text);

System.out.println(matcher.find());
```

</div>


**خروجی:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
false
```

</div>


**چرا؟**

`\d++` تمام ارقام `123` را می‌گیرد و دیگر هیچ رقمی را پس نمی‌دهد.

`\d` آخر نیاز به یک رقم دارد؛ ولی تمام رقم‌ها قبلاً گرفته شده‌اند و Possessive اجازه عقب‌گرد نمی‌دهد.

پس Match شکست می‌خورد.

# **خلاصه تصویری در ذهن**

## **فرض کن ۵ تا توپ داری**

### **1**

### **2**

### **3**

### **4**

### **5**

**Greedy 🟠**

همه ۵ توپ را برمی‌دارد؛ اگر لازم شود، یکی‌یکی پس می‌دهد.

**Lazy 🟢**

ابتدا یک توپ برمی‌دارد؛ اگر لازم باشد توپ‌های بیشتری برمی‌دارد.

**Possessive 🔴**

همه ۵ توپ را برمی‌دارد؛ ولی تحت هیچ شرایطی پس نمی‌دهد.

| Regex  | معنی                                    |
| ------ | --------------------------------------- |
| `\d+`  | Greedy؛ یک یا چند رقم                   |
| `\d+?` | Lazy؛ کمترین تعداد لازم، سپس گسترش      |
| `\d++` | Possessive؛ یک یا چند رقم، بدون عقب‌گرد |
| `.*`   | هر کاراکتری، Greedy                     |
| `.*?`  | هر کاراکتری، Lazy                       |
| `.*+`  | هر کاراکتری، Possessive                 |

**یک نکته مهم برای مصاحبه:** Greedy و Lazy هر دو می‌توانند Backtracking انجام دهند؛ تفاوتشان در نحوه شروع Match است. Possessive Backtracking را در آن بخش از الگو ممنوع می‌کند.

اگر بخواهی، مرحله بعد می‌توانیم همین مبحث را با ۵ سؤال تستی شبیه مصاحبه Java جلو ببریم که خودت خروجی Regexها را حدس بزنی و من جواب‌ها را بررسی کنم.
</div>



<!-- SOURCE: 1.r600.md -->
# File: 1.r600.md

# File: /pragraming/javaCore/collection/1.r600.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

در ادامه، مجموعهای کامل و طبقهبندیشده از سوالات مصاحبه Java Collection Framework گردآوری شده است. این سوالات از منابع معتبر面试ی مختلف استخراج و بر اساس موضوع دستهبندی شدهاند تا مطالعه و مرور آنها آسانتر باشد.

---

### 🧱 دسته اول: مفاهیم پایه و کلیات

این دسته به درک شما از ساختار کلی، مزایا و تفاوتهای بنیادین میپردازد.

- **Collection Framework چیست و چه مزایایی دارد؟** یک API یکپارچه برای ذخیره، بازیابی و دستکاری گروهی از اشیاء فراهم میکند و مزایایی مانند کاهش تلاش برنامهنویسی، افزایش کیفیت و سرعت برنامه، و قابلیت همکاری بین APIهای غیرمرتبط را به همراه دارد.
- **سلسلهمراتب (Hierarchy) Collection Framework را توضیح دهید.** این چارچوب عمدتاً از دو رابط اصلی `Collection` (برای مجموعههای تکعنصری) و `Map` (برای مجموعههای کلید-مقدار) تشکیل شده است. `Collection` خود به زیررابطهای `List`، `Set` و `Queue` تقسیم میشود.
- **تفاوت بین `Collection` و `Collections` چیست؟** `Collection` یک **رابط (Interface)** در سلسلهمراتب است، در حالی که `Collections` یک **کلاس ابزاری (Utility Class)** با متدهای استاتیک برای عملیاتی مانند مرتبسازی (`sort`) و همگامسازی (`synchronizedList`) است.
- **تفاوت بین `List`، `Set` و `Map` را توضیح دهید.** این سه رابط اصلی، سه مدل متفاوت ذخیرهسازی داده را ارائه میدهند:
    - **`List`**: **مرتب** (حفظ ترتیب درج)، **اجازه تکرار** میدهد و از **ایندکس** پشتیبانی میکند.
    - **`Set`**: **بدون ترتیب** (به جز پیادهسازیهای خاص)، **بدون تکرار** و بدون ایندکس.
    - **`Map`**: ذخیرهسازی **کلید-مقدار**، **کلیدها یکتا** هستند و به ازای هر کلید یک مقدار نگهداری میشود.
- **آیا `Map` زیرمجموعهای از `Collection` است؟** خیر. `Map` یک سلسلهمراتب جداگانه دارد و از رابط `Collection` ارثبری نمیکند، زیرا مدل داده آن (کلید-مقدار) با مدل داده `Collection` (مجموعه تکعنصری) متفاوت است.
- **تفاوت بین `Array` و `Collection` (یا `ArrayList`) چیست؟**
    - **اندازه**: `Array` **ثابت** است، اما Collection **قابل تغییر** (داینامیک) است.
    - **نوع داده**: `Array` میتواند **انواعدادههای اولیه (Primitives)** و اشیاء را ذخیره کند، اما Collection **فقط اشیاء** (ارجاعها) را ذخیره میکند.
    - **همگنی**: `Array` میتواند همگن (همه از یک نوع) یا ناهمگن باشد، اما Collection معمولاً با Generics برای نگهداری نوع خاصی از اشیاء تعریف میشود.
- **چرا رابط `Collection` از `Cloneable` و `Serializable` ارثبری نمیکند؟** چون اینها رابطهای **اختیاری (Marker Interfaces)** هستند و الزام کردن آنها برای همه پیادهسازیها منطقی نیست. برای مثال، یک پیادهسازی خاص ممکن است قابلیت کلون شدن یا سریالایز شدن را نداشته باشد.

---

### 📋 دسته دوم: List (لیستها)

سوالات مربوط به `ArrayList`، `LinkedList` و `Vector`.

- **تفاوت بین `ArrayList` و `LinkedList` چیست؟** این تفاوت در **ساختار داده زیرین** و در نتیجه **پیچیدگی زمانی** عملیات مختلف است.
    - **`ArrayList`** از یک **آرایه داینامیک** استفاده میکند. دسترسی به عنصر با ایندکس **O(1)** است، اما درج یا حذف در وسط لیست ممکن است نیاز به جابجایی عناصر داشته باشد (**O(n)**).
    - **`LinkedList`** از یک **لیست پیوندی دوطرفه** استفاده میکند. درج و حذف در ابتدا یا انتها **O(1)** است، اما دسترسی به عنصر با ایندکس **O(n)** است.
- **تفاوت بین `ArrayList` و `Vector` چیست؟** `Vector` **همگامسازی شده (Synchronized)** است و بنابراین **Thread-Safe** است، اما عملکرد آن در محیطهای تکرشتهای کندتر از `ArrayList` است. `Vector` یک کلاس **Legacy** محسوب میشود و استفاده از آن توصیه نمیشود.
- **ظرفیت پیشفرض `ArrayList` چقدر است و چگونه رشد میکند؟** ظرفیت پیشفرض **10** است. زمانی که ظرفیت پر شود، به طور خودکار با فرمول `(oldCapacity * 3/2) + 1` (یا تقریباً 1.5 برابر) افزایش مییابد.
- **آیا `ArrayList` میتواند مقدار `null` را ذخیره کند؟** بله، `ArrayList` میتواند چندین مقدار `null` را ذخیره کند.
- **چگونه یک `List` را مرتب کنیم؟** میتوان از متد `Collections.sort()` برای مرتبسازی طبیعی، یا از `Collections.sort(list, comparator)` و یا متد `list.sort(comparator)` برای مرتبسازی سفارشی استفاده کرد.
- **چگونه عناصر تکراری را از یک `List` حذف کنیم؟** سادهترین راه تبدیل لیست به یک `Set` (مانند `HashSet`) و سپس تبدیل مجدد آن به لیست است. یا میتوان از `Stream` با متد `distinct()` استفاده کرد.
- **چگونه یک `ArrayList` را فقط-خواندنی (Read-Only) کنیم؟** با استفاده از `Collections.unmodifiableList(arrayList)`. هر تلاش برای تغییر آن منجر به `UnsupportedOperationException` میشود.

---

### 🎯 دسته سوم: Set (مجموعهها)

سوالات مربوط به `HashSet`، `LinkedHashSet` و `TreeSet`.

- **`HashSet` چگونه کار میکند و چگونه از تکرار جلوگیری میکند؟** `HashSet` در پشت صحنه از یک **`HashMap`** استفاده میکند. هر عنصری که به `HashSet` اضافه میشود، در واقع به عنوان **کلید (Key)** در `HashMap` ذخیره میشود. از آنجایی که کلیدهای `HashMap` یکتا هستند، `HashSet` نیز به طور خودکار از تکرار جلوگیری میکند.
- **تفاوت بین `HashSet`، `LinkedHashSet` و `TreeSet` چیست؟**
    - **`HashSet`**: **بدون ترتیب**، سریعترین عملکرد را دارد.
    - **`LinkedHashSet`**: **ترتیب درج (Insertion Order)** را حفظ میکند و کمی کندتر از `HashSet` است.
    - **`TreeSet`**: عناصر را **مرتب (Sorted)** نگهداری میکند (بر اساس `Comparable` یا `Comparator`) و کندترین عملکرد را دارد.
- **آیا `HashSet` میتواند مقدار `null` را ذخیره کند؟** بله، `HashSet` میتواند یک مقدار `null` را ذخیره کند.
- **ساختار داده زیرین `TreeSet` چیست؟** `TreeSet` از یک **درخت سرخ-سیاه (Red-Black Tree)** استفاده میکند که یک درخت جستجوی دودویی خود متعادلشونده است.
- **چه زمانی `TreeSet` را به `HashSet` ترجیح میدهید؟** زمانی که به عناصر **مرتبشده** نیاز دارید و یا میخواهید از عملیاتی مانند `ceiling()`، `floor()`، `headSet()` یا `tailSet()` استفاده کنید.

---

### 🗺️ دسته چهارم: Map (نقشهها)

سوالات مربوط به `HashMap`، `LinkedHashMap`، `TreeMap` و `Hashtable`.

- **`HashMap` به طور داخلی چگونه کار میکند؟** `HashMap` از ترکیب **آرایه (Array)** و **لیست پیوندی (LinkedList)** (و از JDK 1.8 به بعد، **درخت سرخ-سیاه**) استفاده میکند. به این ساختار **جدول هش (Hash Table)** میگویند.
    - با استفاده از `hashCode()` کلید، یک ایندکس در آرایه محاسبه میشود.
    - اگر چندین کلید به یک ایندکس هش شوند (**برخورد یا Collision**)، به صورت یک لیست پیوندی در همان خانه ذخیره میشوند. از JDK 1.8، اگر طول این لیست از یک **آستانه (پیشفرض 8)** بیشتر شود، لیست به یک درخت سرخ-سیاه تبدیل میشود تا جستجو سریعتر (از O(n) به O(log n)) انجام شود.
- **تفاوت بین `HashMap` و `Hashtable` چیست؟**
    - **همگامسازی**: `HashMap` **Thread-Safe نیست**، اما `Hashtable` **Thread-Safe** است (اکثر متدهای آن `synchronized` هستند).
    - **کلید/مقدار `null`**: `HashMap` اجازه **یک کلید `null`** و **چندین مقدار `null`** را میدهد. `Hashtable` اجازه **هیچ کلید یا مقدار `null`** را نمیدهد و `NullPointerException` پرتاب میکند.
    - **عملکرد**: `HashMap` معمولاً به دلیل عدم همگامسازی، **سریعتر** است. `Hashtable` یک کلاس **Legacy** است و استفاده از آن توصیه نمیشود.
- **تفاوت بین `HashMap` و `TreeMap` چیست؟** `HashMap` **بدون ترتیب** است و عملکرد سریعتری دارد. `TreeMap` کلیدها را بر اساس **ترتیب طبیعی (Natural Ordering)** یا یک **`Comparator`** مرتب نگه میدارد و کندتر است.
- **تفاوت بین `HashMap` و `LinkedHashMap` چیست؟** `LinkedHashMap` علاوه بر ساختار هش، از یک **لیست پیوندی دوطرفه** نیز استفاده میکند تا **ترتیب درج (Insertion Order)** یا **ترتیب دسترسی (Access Order)** را حفظ کند. این ویژگی برای پیادهسازی کش **LRU (Least Recently Used)** ایدهآل است.
- **منظور از **Load Factor** و **ظرفیت اولیه (Initial Capacity)** در `HashMap` چیست؟**
    - **ظرفیت اولیه**: تعداد سطلها (Buckets) در جدول هش است (پیشفرض 16).
    - **Load Factor**: معیاری برای تعیین زمان **واکشی مجدد (Resize)** است (پیشفرض 0.75). وقتی تعداد ورودیها از `(Capacity * Load Factor)` بیشتر شود، اندازه `HashMap` دو برابر میشود.
- **آیا `Map` میتواند کلید تکراری داشته باشد؟** خیر. کلیدها در `Map` باید **یکتا** باشند. اگر کلید تکراری وارد شود، مقدار قبلی با مقدار جدید **بازنویسی (Overwrite)** میشود.
- **چگونه از یک شیء سفارشی (Custom Object) به عنوان کلید در `HashMap` یا `HashSet` استفاده کنیم؟** باید متدهای `equals()` و `hashCode()` را در کلاس آن شیء **بازنویسی (Override)** کنید تا قراردادهای آنها به درستی رعایت شود و برخورد هش به حداقل برسد.

---

### 🔄 دسته پنجم: Queue و Deque (صف و صف دوطرفه)

- **تفاوت بین `Queue` و `Stack` چیست؟** `Queue` مبتنی بر اصل **FIFO (First-In-First-Out)** است، در حالی که `Stack` مبتنی بر اصل **LIFO (Last-In-First-Out)** است.
- **تفاوت بین `ArrayDeque` و `LinkedList` برای استفاده به عنوان `Queue` چیست؟** `ArrayDeque` به عنوان یک صف، **سریعتر** از `LinkedList` است و از نظر حافظه نیز کارآمدتر است. `LinkedList` سربار حافظه بیشتری برای نگهداری اشارهگرهای گرهها دارد. `ArrayDeque` معمولاً انتخاب بهتری برای پیادهسازی `Queue` و `Deque` است.
- **تفاوت متدهای `remove()` و `poll()` در `Queue` چیست؟** اگر صف خالی باشد، `remove()` یک **استثنا (`NoSuchElementException`)** پرتاب میکند، اما `poll()` مقدار **`null`** را برمیگرداند.
- **`PriorityQueue` چیست و چگونه کار میکند؟** یک صف اولویتدار که عناصر را بر اساس ترتیب طبیعی یا یک `Comparator` مرتب میکند. عنصری که بالاترین اولویت را دارد، همیشه در ابتدای صف (Head) قرار میگیرد و اولین عنصری است که خارج میشود.

---

### 🔁 دسته ششم: Iterator و Iterable

- **تفاوت بین `Iterator` و `ListIterator` چیست؟**
    - **`Iterator`**: میتواند تمام مجموعههای `Collection` را پیمایش کند. فقط به جلو حرکت میکند و از متدهای `hasNext()`، `next()` و `remove()` پشتیبانی میکند.
    - **`ListIterator`**: فقط برای `List`ها استفاده میشود. میتواند در **هر دو جهت** (جلو و عقب) حرکت کند، از ایندکس پشتیبانی میکند و متدهای بیشتری مانند `add()` و `set()` دارد.
- **منظور از **Fail-Fast** و **Fail-Safe** Iterator چیست؟**
    - **Fail-Fast**: اگر مجموعه در حین پیمایش (به جز از طریق خود Iterator) **تغییر ساختاری** پیدا کند (مثلاً `add` یا `remove` شود)، Iterator بلافاصله یک **`ConcurrentModificationException`** پرتاب میکند. اکثر مجموعههای استاندارد (مانند `ArrayList` و `HashMap`) Fail-Fast هستند.
    - **Fail-Safe**: Iterator بر روی یک **کپی** از مجموعه کار میکند، بنابراین تغییر در مجموعه اصلی در حین پیمایش تأثیری بر روی Iterator ندارد و استثنا پرتاب نمیشود. مجموعههای همزمان (مانند `ConcurrentHashMap` و `CopyOnWriteArrayList`) از این نوع هستند.
- **تفاوت بین `Iterator` و `Enumeration` چیست؟** `Enumeration` قدیمیتر است، فقط به جلو حرکت میکند و متد `remove()` را ندارد. `Iterator` جدیدتر است، متد `remove()` دارد و نام متدهای آن کوتاهتر و استانداردتر است.

---

### ⚡ دسته هفتم: همزمانی و Thread-Safety

- **چگونه یک مجموعه را Thread-Safe کنیم؟** میتوان از متدهای کلاس `Collections` مانند `Collections.synchronizedList()`، `synchronizedSet()` و `synchronizedMap()` استفاده کرد. این متدها یک **Wapper** همگامسازیشده دور مجموعه اصلی ایجاد میکنند.
- **تفاوت بین Collection همگامسازیشده (Synchronized) و Collection همزمان (Concurrent) چیست؟**
    - **Synchronized Collections** (مانند `Collections.synchronizedList`): از یک **قفل واحد (Single Lock)** برای کل مجموعه استفاده میکنند. این باعث میشود حتی عملیات خواندنی نیز قفل شوند و **Scalability** پایینی داشته باشند.
    - **Concurrent Collections** (مانند `ConcurrentHashMap` و `CopyOnWriteArrayList`): از تکنیکهای پیشرفتهتری مانند **قفلهای نواری (Lock Striping)** یا **کپی-در-نوشتن (Copy-on-Write)** استفاده میکنند تا چندین Thread بتوانند به طور همزمان بدون مسدود کردن یکدیگر (در اکثر موارد) به مجموعه دسترسی داشته باشند.
- **`ConcurrentHashMap` چگونه از تداخل Threadها جلوگیری میکند؟** در JDK 1.8، `ConcurrentHashMap` از **الگوریتم CAS (Compare-And-Swap)** و ساختار **Node** مشابه `HashMap` استفاده میکند. این طراحی اجازه میدهد تا عملیات خواندن **بدون قفل** انجام شوند و عملیات نوشتن با قفل کردن فقط در سطح **یک سطل (Bucket) خاص** انجام شوند، که منجر به **همزمانی بسیار بالاتر** نسبت به `Hashtable` یا `Collections.synchronizedMap` میشود.
- **`CopyOnWriteArrayList` چیست و چه کاربردی دارد؟** یک پیادهسازی `List` که برای **سناریوهای با خواندن بسیار زیاد و نوشتن کم** بهینه شده است. در هر عملیات نوشتن (add, set, remove)، یک **کپی جدید** از آرایه زیرین ایجاد میشود. این کار باعث میشود عملیات خواندن **هرگز مسدود نشوند** و Iteratorهای آن از نوع **Fail-Safe** باشند، اما نوشتن پرهزینه است.

---

### 📊 دسته هشتم: مقایسهها و عملکرد (Performance)

- **تفاوت بین `Comparable` و `Comparator` چیست؟**
    - **`Comparable`**: یک رابط است که در **خود کلاس** پیادهسازی میشود و **ترتیب طبیعی (Natural Ordering)** را تعریف میکند (`compareTo`). فقط یک ترتیب را میتوان تعریف کرد.
    - **`Comparator`**: یک رابط جداگانه است که میتواند به عنوان یک **استراتژی مرتبسازی** خارجی استفاده شود (`compare`). میتوان چندین `Comparator` مختلف برای یک کلاس تعریف کرد.
- **کدام ساختار داده برای چه سناریویی مناسب است؟ (مقایسه کلی)**
    - **جستجوی سریع بر اساس کلید**: `HashMap`
    - **نگهداری عناصر یکتا**: `HashSet`
    - **نگهداری عناصر یکتا با ترتیب درج**: `LinkedHashSet`
    - **نگهداری عناصر با ترتیب مرتبشده**: `TreeSet` یا `TreeMap`
    - **دسترسی مکرر با ایندکس**: `ArrayList`
    - **درج و حذف مکرر در ابتدا/انتها**: `LinkedList` یا `ArrayDeque`
    - **صف اولویتدار**: `PriorityQueue`
    - **محیطهای همزمان با خواندن بالا**: `ConcurrentHashMap`، `CopyOnWriteArrayList`

---

### 🧠 دسته نهم: سوالات سناریومحور و پیشرفته

این سوالات توانایی شما در انتخاب و استفاده از مجموعه مناسب در موقعیتهای واقعی را میسنجند.

- **برای ذخیره سوابق کارمندان به گونهای که شناسه (ID) هر کارمند یکتا و قابل جستجو باشد، از چه ساختاری استفاده میکنید؟** **`HashMap`**، که در آن `ID` به عنوان **کلید** و شیء `Employee` به عنوان **مقدار** عمل میکند.
- **برنامهای نیاز دارد تا ترتیب وقوع رویدادها را حفظ کند. کدام Collection را انتخاب میکنید؟** برای حفظ ترتیب درج، میتوان از **`LinkedHashSet`** (اگر یکتایی مهم است)، **`ArrayList`** (اگر تکرار مجاز است) یا **`LinkedHashMap`** (اگر ساختار کلید-مقدار نیاز است) استفاده کرد.
- **سیستمی با تعداد بسیار زیاد عملیات خواندن و تعداد کمی عملیات نوشتن به صورت همزمان دارید. کدام Collection بهترین است؟** **`ConcurrentHashMap`** برای ساختار `Map` و **`CopyOnWriteArrayList`** برای ساختار `List` گزینههای ایدهآلی هستند.
- **چگونه یک لیست از اشیاء `Student` را بر اساس نمره (grade) آنها مرتب میکنید؟** با پیادهسازی رابط **`Comparator`** برای کلاس `Student` و استفاده از `Collections.sort(students, comparator)` یا `students.sort(comparator)`.
- **در حال ساخت یک زمانبند (Scheduler) هستید که همیشه باید وظیفهای با بالاترین اولویت را اجرا کند. از چه ساختار داده استفاده میکنید؟** **`PriorityQueue`** بهترین انتخاب است، زیرا عنصر با بالاترین اولویت را همیشه در دسترس نگه میدارد.
- **چرا متغیر `modCount` در مجموعههای استاندارد جاوا (مانند `ArrayList`) استفاده میشود و چگونه کار میکند؟** `modCount` تعداد دفعات تغییر ساختاری مجموعه را ردیابی میکند. Iteratorها از این متغیر برای تشخیص تغییرات همزمان (Concurrent Modification) استفاده میکنند و در صورت تغییر، **`ConcurrentModificationException`** پرتاب میکنند (رفتار Fail-Fast).
- **چگونه یک Collection سفارشی پیادهسازی میکنید که اعداد اولیه (`int`) را برای صرفهجویی در حافظه ذخیره کند (به جای استفاده از `List<Integer>`)؟** برای جلوگیری از **Autoboxing** و سربار حافظه اشیاء `Integer`، باید یک پیادهسازی سفارشی ایجاد کنید که از یک **آرایه اولیه** (`int[]`) در پشت صحنه استفاده کند و متدهای مورد نیاز را پیادهسازی نماید.

---

### 💎 جمعبندی و نکات کلیدی برای مصاحبه

- **درک عمیق `HashMap`** بسیار مهم است: نحوه محاسبه هش، مدیریت برخورد (Collision)، Load Factor و تبدیل لیست به درخت سرخ-سیاه.
- **تفاوتهای ظریف** بین پیادهسازیهای مشابه (مثل `ArrayList` و `LinkedList`، `HashMap` و `Hashtable`، `HashSet` و `TreeSet`) را به خوبی بشناسید.
- **مفهوم Fail-Fast و Fail-Safe** و تفاوت `ConcurrentHashMap` با `Collections.synchronizedMap` از سوالات کلاسیک و پرتکرار است.
- توانایی **انتخاب Collection مناسب برای یک سناریوی خاص**، نشاندهنده تسلط شما بر مباحث عملکردی و طراحی است.
</div>



<!-- SOURCE: 2.r601.md -->
# File: 2.r601.md

# File: /pragraming/javaCore/collection/2.r601.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# 📝 آزمون جامع Java Collection Framework

**مدت زمان پیشنهادی:** ۹۰ دقیقه  
**مجموع امتیاز:** ۱۰۰  
**تعداد سوالات:** ۶۰ سوال در ۶ بخش

> ⚠️ ابتدا بدون نگاه کردن به پاسخنامه، به سوالات پاسخ دهید. پاسخنامه در انتهای آزمون قرار دارد.

---

## بخش اول: سوالات چندگزینهای (۲۰ سوال – هر کدام ۱ امتیاز)

**۱.** کدام رابط (Interface) در سلسلهمراتب Collection Framework **وجود ندارد**؟
- الف) `List`
- ب) `Set`
- ج) `Map`
- د) `Array`

**۲.** ظرفیت پیشفرض (Initial Capacity) یک `ArrayList` چقدر است؟
- الف) ۰
- ب) ۱۰
- ج) ۱۶
- د) ۳۲

**۳.** کدام Collection اجازه ذخیره **یک** مقدار `null` را میدهد؟
- الف) `Hashtable`
- ب) `TreeMap`
- ج) `HashSet`
- د) `ArrayDeque`

**۴.** ساختار داده زیرین `TreeSet` چیست؟
- الف) جدول هش
- ب) لیست پیوندی دوطرفه
- ج) درخت سرخ-سیاه (Red-Black Tree)
- د) آرایه داینامیک

**۵.** کدام یک از مجموعههای زیر **Thread-Safe** است؟
- الف) `ArrayList`
- ب) `HashMap`
- ج) `Hashtable`
- د) `LinkedList`

**۶.** متد `poll()` در `Queue` زمانی که صف خالی باشد چه رفتاری دارد؟
- الف) `NoSuchElementException` پرتاب میکند
- ب) `null` برمیگرداند
- ج) `-1` برمیگرداند
- د) برنامه را متوقف میکند

**۷.** در `HashMap`، مقدار پیشفرض **Load Factor** چقدر است؟
- الف) ۰.۵
- ب) ۰.۷۵
- ج) ۱.۰
- د) ۱.۵

**۸.** کدام Collection **ترتیب درج** را حفظ میکند؟
- الف) `HashSet`
- ب) `TreeSet`
- ج) `LinkedHashSet`
- د) `PriorityQueue`

**۹.** از کدام نسخه JDK به بعد، `HashMap` در صورت طولانی شدن لیست پیوندی، آن را به درخت تبدیل میکند؟
- الف) JDK 1.6
- ب) JDK 1.7
- ج) JDK 1.8
- د) JDK 11

**۱۰.** کدام گزینه درباره `ArrayDeque` **نادرست** است؟
- الف) از اصل FIFO پشتیبانی میکند
- ب) سریعتر از `LinkedList` به عنوان صف عمل میکند
- ج) اجازه ذخیره `null` را میدهد
- د) میتواند به عنوان `Stack` نیز استفاده شود

**۱۱.** تفاوت اصلی `Comparable` و `Comparator` چیست؟
- الف) `Comparable` فقط برای `List` است
- ب) `Comparable` در خود کلاس پیادهسازی میشود، `Comparator` خارجی است
- ج) `Comparator` فقط یک ترتیب را پشتیبانی میکند
- د) هیچ تفاوتی ندارند

**۱۲.** کدام Iterator از نوع **Fail-Fast** است؟
- الف) Iterator در `ConcurrentHashMap`
- ب) Iterator در `CopyOnWriteArrayList`
- ج) Iterator در `ArrayList`
- د) Iterator در `ConcurrentLinkedQueue`

**۱۳.** کدام متد برای ایجاد یک لیست فقط-خواندنی استفاده میشود؟
- الف) `Collections.readOnlyList()`
- ب) `Collections.unmodifiableList()`
- ج) `List.freeze()`
- د) `Collections.immutableList()`

**۱۴.** در `HashMap`، اگر کلیدی تکراری وارد شود چه اتفاقی میافتد؟
- الف) استثنا پرتاب میشود
- ب) کلید جدید نادیده گرفته میشود
- ج) مقدار قبلی با مقدار جدید بازنویسی میشود
- د) یک کلید جدید با پسوند ایجاد میشود

**۱۵.** کدام Collection برای پیادهسازی کش **LRU** مناسبتر است؟
- الف) `HashMap`
- ب) `TreeMap`
- ج) `LinkedHashMap`
- د) `ConcurrentHashMap`

**۱۶.** در `ConcurrentHashMap` (JDK 1.8)، عملیات خواندن چگونه انجام میشود؟
- الف) با قفل کامل جدول
- ب) با قفل در سطح سطل (Bucket)
- ج) بدون قفل (با استفاده از `volatile` و CAS)
- د) با قفل در سطح کلید

**۱۷.** کدام رابط فقط برای پیمایش `List`ها طراحی شده است؟
- الف) `Iterator`
- ب) `ListIterator`
- ج) `Enumeration`
- د) `Spliterator`

**۱۸.** کدام مجموعه **بدون ترتیب** است و **سریعترین** عملکرد جستجو را دارد؟
- الف) `TreeSet`
- ب) `LinkedHashSet`
- ج) `HashSet`
- د) `ArrayList`

**۱۹.** فرمول رشد ظرفیت `ArrayList` زمانی که پر میشود، کدام است؟
- الف) `oldCapacity * 2`
- ب) `oldCapacity * 1.5`
- ج) `oldCapacity + 10`
- د) `oldCapacity * 3`

**۲۰.** کدام گزینه درباره `Vector` **صحیح** است؟
- الف) Thread-Safe نیست
- ب) از JDK 1.2 به بعد توصیه میشود
- ج) همگامسازیشده است و کلاس Legacy محسوب میشود
- د) اجازه ذخیره `null` را نمیدهد

---

## بخش دوم: صحیح / غلط (۱۰ سوال – هر کدام ۱ امتیاز)

**۲۱.** `Map` زیرمجموعهای از رابط `Collection` است. ☐ صحیح ☐ غلط

**۲۲.** `HashSet` میتواند چندین مقدار `null` را ذخیره کند. ☐ صحیح ☐ غلط

**۲۳.** `LinkedList` برای دسترسی تصادفی (Random Access) به عناصر سریعتر از `ArrayList` است. ☐ صحیح ☐ غلط

**۲۴.** `TreeMap` کلیدها را بر اساس ترتیب طبیعی یا `Comparator` مرتب نگه میدارد. ☐ صحیح ☐ غلط

**۲۵.** `Collections.synchronizedList()` یک لیست با قفل واحد (Single Lock) ایجاد میکند. ☐ صحیح ☐ غلط

**۲۶.** `CopyOnWriteArrayList` برای سناریوهایی با نوشتن زیاد و خواندن کم مناسب است. ☐ صحیح ☐ غلط

**۲۷.** `PriorityQueue` عناصر را بر اساس اولویت مرتب میکند و عنصر با بالاترین اولویت اول خارج میشود. ☐ صحیح ☐ غلط

**۲۸.** `Iterator` در `ArrayList` از نوع Fail-Safe است. ☐ صحیح ☐ غلط

**۲۹.** رابط `Collection` از `Cloneable` و `Serializable` ارثبری میکند. ☐ صحیح ☐ غلط

**۳۰.** `ArrayDeque` اجازه ذخیره عناصر `null` را نمیدهد. ☐ صحیح ☐ غلط

---

## بخش سوم: جای خالی را پر کنید (۱۰ سوال – هر کدام ۱ امتیاز)

**۳۱.** در `HashSet`، هر عنصر در واقع به عنوان ________ در یک `HashMap` ذخیره میشود.

**۳۲.** رابط ________ برای پیمایش دوطرفه در `List` استفاده میشود و متدهای `add()` و `set()` را دارد.

**۳۳.** وقتی Load Factor در `HashMap` پر شود، اندازه جدول ________ برابر میشود.

**۳۴.** کلاس ابزاری ________ متدهای استاتیک مانند `sort()` و `synchronizedList()` را ارائه میدهد.

**۳۵.** برای استفاده از یک شیء سفارشی به عنوان کلید در `HashMap`، باید متدهای `equals()` و ________ را بازنویسی کنیم.

**۳۶.** مجموعههای همزمان مانند `ConcurrentHashMap` از Iterator از نوع ________ استفاده میکنند.

**۳۷.** `TreeSet` از ساختار داده ________ استفاده میکند.

**۳۸.** متد ________ در `Queue` در صورت خالی بودن صف، استثنا پرتاب میکند (به جای بازگرداندن `null`).

**۳۹.** رابط ________ برای مقایسه و مرتبسازی خارجی اشیاء استفاده میشود.

**۴۰.** در `ArrayList`، عملیات درج در وسط لیست دارای پیچیدگی زمانی ________ است.

---

## بخش چهارم: تحلیل کد و خروجی (۵ سوال – هر کدام ۳ امتیاز)

**۴۱.** خروجی کد زیر چیست؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
List<String> list = new ArrayList<>();
list.add("A");
list.add("B");
list.add("A");
list.add("C");
Set<String> set = new HashSet<>(list);
System.out.println(set.size());
```

</div>


**۴۲.** خروجی کد زیر چیست؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Map<String, Integer> map = new HashMap<>();
map.put("a", 1);
map.put("b", 2);
map.put("a", 3);
System.out.println(map.get("a") + " " + map.size());
```

</div>


**۴۳.** چه اتفاقی میافتد؟ خروجی را بنویسید.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
List<String> list = new ArrayList<>();
list.add("X");
list.add("Y");
Iterator<String> it = list.iterator();
while (it.hasNext()) {
    String s = it.next();
    if (s.equals("X")) {
        list.remove("X");
    }
}
System.out.println(list);
```

</div>


**۴۴.** خروجی کد زیر چیست؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
TreeSet<Integer> set = new TreeSet<>();
set.add(5);
set.add(1);
set.add(3);
set.add(1);
System.out.println(set);
```

</div>


**۴۵.** خروجی کد زیر چیست؟

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Deque<Integer> deque = new ArrayDeque<>();
deque.push(1);
deque.push(2);
deque.push(3);
System.out.println(deque.pop() + " " + deque.peek());
```

</div>


---

## بخش پنجم: پاسخ کوتاه (۱۰ سوال – هر کدام ۲ امتیاز)

**۴۶.** تفاوت اصلی `ArrayList` و `LinkedList` را از نظر ساختار داده و پیچیدگی زمانی دسترسی به عنصر توضیح دهید.

**۴۷.** چرا `HashMap` اجازه یک کلید `null` را میدهد اما `Hashtable` نمیدهد؟

**۴۸.** مفهوم **Fail-Fast** را توضیح دهید و یک مثال از یک Collection که این رفتار را دارد بنویسید.

**۴۹.** تفاوت `Collections.synchronizedMap()` و `ConcurrentHashMap` را از نظر مکانیزم قفل توضیح دهید.

**۵۰.** چرا `String` و `Integer` کلیدهای مناسبی برای `HashMap` هستند؟

**۵۱.** تفاوت `remove()` و `poll()` در `Queue` چیست؟

**۵۲.** مفهوم **Autoboxing** چیست و چه تاثیری بر عملکرد Collectionها دارد؟

**۵۳.** چگونه میتوان یک `List` را مرتب کرد؟ (حداقل دو روش)

**۵۴.** چه زمانی `LinkedHashSet` را به `HashSet` ترجیح میدهید؟

**۵۵.** تفاوت `Iterator` و `Enumeration` را بنویسید.

---

## بخش ششم: سوالات سناریومحور (۵ سوال – هر کدام ۵ امتیاز)

**۵۶.** در حال طراحی یک سیستم **کش (Cache)** هستید که باید عناصر **کمتر استفادهشده (LRU)** را حذف کند. چه Collectionای انتخاب میکنید؟ پیادهسازی خود را توضیح دهید و دلیل انتخاب را بیان کنید.

**۵۷.** یک برنامه **چندرشتهای (Multi-threaded)** دارید که در آن چندین Thread به طور همزمان یک `Map` را میخوانند و به ندرت مینویسند. کدام پیادهسازی `Map` را انتخاب میکنید و چرا؟ مزایای آن نسبت به `Hashtable` چیست؟

**۵۸.** نیاز به ذخیره **دانشجویان** دارید به گونهای که:
- هر دانشجو با **شماره دانشجویی یکتا** شناسایی شود
- بتوانید به سرعت دانشجو را با شماره دانشجویی پیدا کنید
- گاهی نیاز دارید دانشجویان را بر اساس **معدل** مرتب کنید

چه ساختار دادههایی انتخاب میکنید؟ آیا از یک ساختار یا ترکیبی از چند ساختار استفاده میکنید؟ توضیح دهید.

**۵۹.** یک صف **اولویتدار** برای سیستم پشتیبانی (Help Desk) نیاز دارید که در آن تیکتهای **فوری** همیشه قبل از تیکتهای **عادی** پردازش شوند. چه Collectionای استفاده میکنید؟ چگونه اولویت را تعریف میکنید؟ یک طرح کلی از کد ارائه دهید.

**۶۰.** در یک برنامه، لیستی از **کلمات** دارید و میخواهید:
- کلمات تکراری را حذف کنید
- تعداد تکرار هر کلمه را بشمارید
- کلمات را به ترتیب **الفبایی** نمایش دهید

چه Collectionهایی استفاده میکنید و چگونه این کار را انجام میدهید؟ طرح کلی کد را بنویسید.

---

# ✅ پاسخنامه

## بخش اول: چندگزینهای

| سوال | پاسخ | سوال | پاسخ |
|------|------|------|------|
| ۱ | د | ۱۱ | ب |
| ۲ | ب | ۱۲ | ج |
| ۳ | ج | ۱۳ | ب |
| ۴ | ج | ۱۴ | ج |
| ۵ | ج | ۱۵ | ج |
| ۶ | ب | ۱۶ | ج |
| ۷ | ب | ۱۷ | ب |
| ۸ | ج | ۱۸ | ج |
| ۹ | ج | ۱۹ | ب |
| ۱۰ | ج | ۲۰ | ج |

---

## بخش دوم: صحیح / غلط

| سوال | پاسخ | توضیح |
|------|------|-------|
| ۲۱ | **غلط** | `Map` یک سلسلهمراتب جداگانه دارد و از `Collection` ارثبری نمیکند. |
| ۲۲ | **غلط** | `HashSet` فقط **یک** مقدار `null` را ذخیره میکند (چون عناصر یکتا هستند). |
| ۲۳ | **غلط** | `ArrayList` دسترسی تصادفی **O(1)** دارد، `LinkedList` دسترسی **O(n)** دارد. |
| ۲۴ | **صحیح** | — |
| ۲۵ | **صحیح** | — |
| ۲۶ | **غلط** | `CopyOnWriteArrayList` برای **خواندن زیاد و نوشتن کم** مناسب است. |
| ۲۷ | **صحیح** | — |
| ۲۸ | **غلط** | Iterator در `ArrayList` از نوع **Fail-Fast** است. |
| ۲۹ | **غلط** | این دو رابط **اختیاری (Marker)** هستند و `Collection` از آنها ارثبری نمیکند. |
| ۳۰ | **صحیح** | `ArrayDeque` اجازه ذخیره `null` را نمیدهد و `NullPointerException` پرتاب میکند. |

---

## بخش سوم: جای خالی

| سوال | پاسخ |
|------|------|
| ۳۱ | **کلید (Key)** |
| ۳۲ | **`ListIterator`** |
| ۳۳ | **دو (۲)** |
| ۳۴ | **`Collections`** |
| ۳۵ | **`hashCode()`** |
| ۳۶ | **Fail-Safe** |
| ۳۷ | **درخت سرخ-سیاه (Red-Black Tree)** |
| ۳۸ | **`remove()`** |
| ۳۹ | **`Comparator`** |
| ۴۰ | **O(n)** |

---

## بخش چهارم: تحلیل کد

**۴۱.** خروجی: **۳**
> توضیح: `HashSet` مقادیر تکراری ("A") را حذف میکند. عناصر یکتا: "A"، "B"، "C" → اندازه = ۳.

**۴۲.** خروجی: **۳ ۲**
> توضیح: مقدار "a" ابتدا ۱ بود، سپس با ۳ بازنویسی شد. تعداد کلیدها: "a" و "b" = ۲. پس خروجی: `3 2`.

**۴۳.** خروجی: **`ConcurrentModificationException`**
> توضیح: حذف عنصر از لیست در حین پیمایش با Iterator (بدون استفاده از `it.remove()`) باعث پرتاب این استثنا میشود (رفتار Fail-Fast).

**۴۴.** خروجی: **`[1, 3, 5]`**
> توضیح: `TreeSet` عناصر را مرتب میکند و مقادیر تکراری (۱) را حذف میکند.

**۴۵.** خروجی: **`3 2`**
> توضیح: `push()` عناصر را به ابتدای Deque اضافه میکند (مثل Stack). ترتیب داخلی: `[3, 2, 1]`. `pop()` عنصر ۳ را برمیدارد و برمیگرداند. `peek()` عنصر ۲ را برمیگرداند.

---

## بخش پنجم: پاسخ کوتاه

**۴۶.** `ArrayList` از **آرایه داینامیک** استفاده میکند و دسترسی با ایندکس **O(1)** است. `LinkedList` از **لیست پیوندی دوطرفه** استفاده میکند و دسترسی با ایندکس **O(n)** است. اما درج/حذف در ابتدا/انتها در `LinkedList` سریعتر است (**O(1)**).

**۴۷.** `HashMap` یک پیادهسازی جدیدتر است و طراحی آن اجازه میدهد کلید `null` را در سطل (Bucket) شماره ۰ ذخیره کند. `Hashtable` یک کلاس Legacy است که در زمان طراحی آن، `null` به عنوان کلید مجاز نبود و متدهای آن (`hashCode()` و `equals()`) روی `null` فراخوانی میشوند که منجر به `NullPointerException` میشود.

**۴۸.** **Fail-Fast**: اگر مجموعه در حین پیمایش به صورت ساختاری تغییر کند (به جز از طریق خود Iterator)، Iterator بلافاصله `ConcurrentModificationException` پرتاب میکند. این رفتار با استفاده از متغیر `modCount` پیادهسازی میشود. مثال: `ArrayList`، `HashMap`، `HashSet`.

**۴۹.** `Collections.synchronizedMap()` از یک **قفل واحد (Single Lock)** برای کل Map استفاده میکند، بنابراین حتی عملیات خواندن نیز قفل میشوند. اما `ConcurrentHashMap` از **قفل در سطح سطل (Bucket-level Locking)** و **CAS** استفاده میکند و عملیات خواندن **بدون قفل** انجام میشوند. این باعث **Scalability** و **همزمانی بسیار بالاتر** میشود.

**۵۰.** `String` و `Integer` **غیرقابل تغییر (Immutable)** هستند، بنابراین `hashCode()` آنها در طول عمر شیء ثابت میماند. همچنین متدهای `equals()` و `hashCode()` آنها به درستی پیادهسازی شدهاند. اگر کلید قابل تغییر باشد، ممکن است `hashCode()` آن تغییر کند و کلید در `HashMap` گم شود.

**۵۱.** `remove()` در صورت خالی بودن صف **`NoSuchElementException`** پرتاب میکند، اما `poll()` مقدار **`null`** برمیگرداند.

**۵۲.** **Autoboxing** تبدیل خودکار بین انواع اولیه (Primitive) و کلاسهای Wrapper (مثل `int` و `Integer`) است. Collectionها فقط میتوانند اشیاء را ذخیره کنند، بنابراین استفاده از `List<Integer>` به جای `int[]` باعث سربار حافظه و عملکرد میشود. برای دادههای حجیم اولیه، استفاده از آرایههای اولیه یا کتابخانههای تخصصی (مثل FastUtil) توصیه میشود.

**۵۳.** دو روش:
1. `Collections.sort(list)` – برای مرتبسازی طبیعی (نیازمند `Comparable`)
2. `list.sort(comparator)` یا `Collections.sort(list, comparator)` – برای مرتبسازی سفارشی
   همچنین میتوان از `Stream.sorted()` استفاده کرد.

**۵۴.** زمانی که علاوه بر **یکتایی** عناصر، به **حفظ ترتیب درج** نیز نیاز دارید. `LinkedHashSet` با استفاده از یک لیست پیوندی داخلی، ترتیب درج را حفظ میکند، اما کمی کندتر از `HashSet` است.

**۵۵.** `Enumeration` قدیمیتر است، فقط به جلو حرکت میکند، متد `remove()` ندارد و نام متدهای آن (`hasMoreElements()`، `nextElement()`) طولانیتر است. `Iterator` جدیدتر است، متد `remove()` دارد و نام متدهای آن (`hasNext()`، `next()`) کوتاهتر و استانداردتر است.

---

## بخش ششم: سناریومحور

**۵۶. کش LRU:**
- **انتخاب:** `LinkedHashMap` با پارامتر `accessOrder = true`.
- **دلیل:** `LinkedHashMap` میتواند ترتیب دسترسی را حفظ کند. با بازنویسی متد `removeEldestEntry()`، میتوان به طور خودکار قدیمیترین عنصر را حذف کرد.
- **طرح کلی:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
class LRUCache<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;
    LRUCache(int capacity) {
        super(capacity, 0.75f, true); // accessOrder = true
        this.capacity = capacity;
    }
    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}
```

</div>


**۵۷. Map چندرشتهای:**
- **انتخاب:** `ConcurrentHashMap`.
- **دلیل:** عملیات خواندن **بدون قفل** انجام میشوند و نوشتن با **قفل در سطح سطل** انجام میشود. این باعث همزمانی بالا میشود.
- **مزایا نسبت به `Hashtable`:** `Hashtable` از قفل واحد برای کل جدول استفاده میکند و عملیات خواندن را نیز مسدود میکند. `ConcurrentHashMap` بسیار سریعتر و مقیاسپذیرتر است.

**۵۸. سیستم دانشجویی:**
- **ساختار اصلی:** `HashMap<Long, Student>` برای جستجوی سریع بر اساس شماره دانشجویی (O(1)).
- **برای مرتبسازی بر اساس معدل:** میتوان از یک `TreeSet<Student>` با یک `Comparator` سفارشی استفاده کرد، یا در صورت نیاز، از `List` و `Collections.sort()`.
- **ترکیب پیشنهادی:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
Map<Long, Student> byId = new HashMap<>();
TreeSet<Student> byGpa = new TreeSet<>(
    Comparator.comparingDouble(Student::getGpa).thenComparing(Student::getId)
);
```

</div>

> نکته: هر دو ساختار باید همگام نگه داشته شوند (هنگام افزودن/حذف، هر دو بهروزرسانی شوند).

**۵۹. صف اولویتدار Help Desk:**
- **انتخاب:** `PriorityQueue<Ticket>`.
- **تعریف اولویت:** `Ticket` باید `Comparable` را پیادهسازی کند یا یک `Comparator` سفارشی تعریف شود که تیکتهای فوری را بالاتر قرار دهد.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
class Ticket implements Comparable<Ticket> {
    enum Priority { URGENT, NORMAL }
    Priority priority;
    long timestamp;
    @Override
    public int compareTo(Ticket other) {
        int cmp = this.priority.compareTo(other.priority);
        if (cmp != 0) return cmp; // URGENT قبل از NORMAL
        return Long.compare(this.timestamp, other.timestamp); // FIFO برای هماولویت
    }
}
PriorityQueue<Ticket> queue = new PriorityQueue<>();
```

</div>


**۶۰. شمارش کلمات:**
- **حذف تکراری + شمارش:** `HashMap<String, Integer>` یا `TreeMap<String, Integer>`.
- **مرتبسازی الفبایی:** `TreeMap` به طور خودکار کلیدها را مرتب میکند.
- **طرح کلی:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```java
String[] words = {"apple", "banana", "apple", "cherry", "banana", "apple"};
Map<String, Integer> wordCount = new TreeMap<>();
for (String word : words) {
    wordCount.merge(word, 1, Integer::sum);
}
// نمایش مرتبشده
wordCount.forEach((word, count) -> System.out.println(word + ": " + count));
```

</div>

> اگر فقط یکتایی و شمارش نیاز بود و ترتیب مهم نبود، `HashMap` سریعتر بود. اما برای نمایش الفبایی، `TreeMap` ایدهآل است.

---

## 📊 جدول امتیازدهی

| بخش | تعداد سوال | امتیاز هر سوال | مجموع |
|------|-----------|----------------|-------|
| اول: چندگزینهای | ۲۰ | ۱ | ۲۰ |
| دوم: صحیح/غلط | ۱۰ | ۱ | ۱۰ |
| سوم: جای خالی | ۱۰ | ۱ | ۱۰ |
| چهارم: تحلیل کد | ۵ | ۳ | ۱۵ |
| پنجم: پاسخ کوتاه | ۱۰ | ۲ | ۲۰ |
| ششم: سناریومحور | ۵ | ۵ | ۲۵ |
| **مجموع** | **۶۰** | — | **۱۰۰** |

### 🎯 ارزیابی نهایی:
- **۹۰–۱۰۰:** تسلط عالی – آماده مصاحبههای ارشد
- **۷۵–۸۹:** خوب – نیاز به مرور چند مبحث خاص
- **۶۰–۷۴:** متوسط – مرور کامل `HashMap` و همزمانی توصیه میشود
- **زیر ۶۰:** نیاز به مطالعه مجدد مبانی و تمرین عملی

موفق باشید! 🚀
</div>



<!-- SOURCE: 1.md -->
# File: 1.md

# File: /pragraming/javaCore/java 11/1.md

Moving from Java 8 to Java 11 is a significant step. While Java 8 introduced major language features like Lambdas and Streams, Java 11 consolidates many improvements made in versions 9 and 10, focusing on performance, modern APIs, and a leaner runtime. Here is a breakdown of the key differences.

### 🚀 Key Language & API Features

Java 11 brings several new tools to make your code more concise and capable.

**Local Variable Type Inference (`var`)**
Introduced in Java 10 and refined in 11, `var` lets you declare local variables without explicitly stating their type. The compiler infers the type from the initializer, making code cleaner, especially with complex generics.
```java
// Java 8
List<String> names = new ArrayList<>();
// Java 11
var names = new ArrayList<String>();
```
In Java 11, you can also use `var` in lambda parameters for consistency and to apply annotations.

**New String Methods**
Java 11 adds several utility methods to the `String` class that simplify common text-processing tasks:
*   **`isBlank()`**: Checks if a string is empty or contains only whitespace.
*   **`lines()`**: Returns a stream of lines extracted from the string.
*   **`strip()`, `stripLeading()`, `stripTrailing()`**: Remove leading/trailing whitespace (more Unicode-aware than `trim()`).
*   **`repeat(int)`**: Returns a string repeated a given number of times.

**Standardized HTTP Client**
Java 11 includes a modern `HttpClient` API (`java.net.http`) that replaces the legacy `HttpURLConnection`. It supports **HTTP/1.1, HTTP/2, and WebSocket**, and offers both **synchronous and asynchronous** programming models, making it much easier to build modern networked applications.

**Single-File Source-Code Launch**
You can now run a Java source file directly with `java MyFile.java`, without a separate compilation step. This is great for quick scripts and prototyping.

### ⚡ Performance & JVM Enhancements

Java 11 offers tangible performance benefits, primarily through a new default garbage collector and a modular runtime.

**The G1 Garbage Collector is Now Default**
Java 8 used Parallel GC as default, but Java 11 switched to the **G1 (Garbage-First) GC**. G1 is designed for better pause-time predictability and higher throughput, especially for large heaps. Benchmarks often show G1 in Java 11 outperforming Java 8's collectors.
*   A performance comparison for a specific workload showed **JDK 11 + G1** achieving a lower average GC pause time (177ms) and higher throughput (94.7%) compared to **JDK 8 + CMS** (311ms, 92.7%).

**The Module System (Project Jigsaw)**
While optional for running existing code, the module system (`JPMS`) is the most profound change. It enables you to create a **custom, minimal runtime image** containing only the modules your application needs using the `jlink` tool. This can drastically reduce the application's footprint and startup time, which is ideal for microservices and containers.

### 🛠️ Tooling & Diagnostics

Java 11 makes powerful diagnostic tools available to everyone.

**Java Flight Recorder (JFR) is Open Source**
JFR, a low-overhead profiling and event-recording tool, was a **commercial feature** in Oracle JDK 8. In Java 11, it is **open source and free to use** in any OpenJDK build. This is a major win for performance analysis and troubleshooting in production.

### ⚠️ Removals and Deprecations (Migration Essentials)

Upgrading from 8 to 11 is not entirely seamless because several components were removed or deprecated.

**Java EE and CORBA Modules Removed**
The JDK no longer bundles Java EE APIs like **JAXB, JAX-WS, and CORBA**. If your application uses these, you must add them as explicit external dependencies (e.g., via Maven or Gradle).

**JavaFX Decoupled**
JavaFX is no longer part of the JDK. It is now a separate project (OpenJFX) that must be included as a dependency if you need it.

**Applet API Deprecated**
The Applet API, already on its way out, is deprecated in Java 11.

**Internal APIs Encapsulated**
Access to many internal APIs (like `sun.misc.Unsafe`) is restricted. While some still work, relying on them is risky and they should be replaced.

### 📋 Migration Checklist (High-Level)

1.  **Analyze**: Use the `jdeps` tool to analyze your dependencies and identify any usage of internal APIs or removed modules.
2.  **Update Dependencies**: Replace removed Java EE APIs with standalone libraries (e.g., `javax.xml.bind:jaxb-api`). Ensure your frameworks (Spring Boot, etc.) and build plugins support Java 11.
3.  **Compile & Test**: Compile your code with JDK 11 and run your full test suite. Pay attention to warnings and errors related to reflection and classloaders.
4.  **Consider `var` and New APIs**: Gradually adopt `var`, new String methods, and the new HTTP Client to modernize your codebase.

### 💎 Summary: Which to Choose?

Java 8 remains a stable and widely used platform, but it is no longer receiving public updates. **Java 11 is the modern baseline** for enterprise development. It offers better performance (G1 GC), a richer API (HTTP Client, String methods), free diagnostics (JFR), and a path to smaller, more efficient deployments (modules, `jlink`). The migration effort is primarily related to replacing removed Java EE dependencies, but the long-term benefits in performance, security, and developer productivity make it a worthwhile investment.



<!-- SOURCE: 1.md -->
# File: 1.md

# File: /pragraming/javaCore/java 21/1.md

Java 21 is the successor to Java 17 as the latest Long-Term Support (LTS) release, and the jump between them represents one of the most significant upgrades in recent Java history. While both are LTS versions, Java 21 introduces transformative features—most notably **Virtual Threads**—that fundamentally change how you build concurrent applications, alongside major improvements to the language syntax and core libraries.

### 🚀 The Headline Act: Virtual Threads (Concurrency Reinvented)
The biggest practical shift from Java 17 to 21 is the standardization of **Virtual Threads (JEP 444)**. In Java 17, you are limited to "platform threads," which are expensive OS-level resources (using 1–2 MB of memory each). This caps your concurrency at a few thousand threads, making high-throughput I/O-bound applications difficult to scale without complex reactive programming.

Java 21 flips this model. Virtual threads are lightweight (using ~100 KB) and are managed by the JVM, not the OS. This allows you to spawn **millions of threads** in a single JVM. You can now write simple, familiar blocking code while achieving the scalability previously reserved for asynchronous frameworks.
*   **Performance Impact**: In I/O-intensive scenarios, benchmarks show Java 21 can deliver **2–3x higher throughput** compared to Java 17, with thread stack memory usage dropping by over 90%. For example, one real-world test measured a drop from **3460ms to 1271ms** for 100 concurrent requests (nearly 3x faster) after migrating to virtual threads.

### ✨ Language Evolution: More Expressive, Less Boilerplate
Java 21 finalizes several language features that were only previews or absent in Java 17, making your code more concise and readable.

*   **Pattern Matching for `switch` (Final in 21)**: In Java 17, this was only a preview feature. Java 21 makes it a standard tool. You can now switch on the *type* of an object, eliminating verbose `if-else` chains and explicit casts.
    ```java
    // Java 17 (verbose)
    if (obj instanceof String) {
        String s = (String) obj;
        return s.toUpperCase();
    } else if (obj instanceof Integer) {
        Integer i = (Integer) obj;
        return i.toString();
    }
    // Java 21 (pattern matching)
    return switch (obj) {
        case String s -> s.toUpperCase();
        case Integer i -> i.toString();
        case null -> "null";
        default -> "unknown";
    };
    ```
*   **Record Patterns (Final in 21)**: This feature, previewed in Java 19, lets you deconstruct a `record` directly in a pattern match, extracting its components without calling accessor methods.
    ```java
    // Destructuring a record in a switch
    case Point(var x, var y) -> "Point at (" + x + ", " + y + ")";
    ```
*   **String Templates (Preview in 21)**: Introduced as a preview feature, this provides a safer and more readable way to embed expressions in strings compared to concatenation or `String.format()`. It uses template processors (like `STR`) to prevent injection attacks.
    ```java
    // Preview feature (requires --enable-preview)
    String message = STR."Hello, \{name}! You have \{count} messages.";
    ```

### 📚 Core Library Upgrades
*   **Sequenced Collections (JEP 431)**: Java 17's collections framework lacked a common interface for ordered collections, making it awkward to get the first/last element or iterate in reverse. Java 21 introduces `SequencedCollection`, `SequencedSet`, and `SequencedMap`, providing uniform methods like `getFirst()`, `getLast()`, and `reversed()` across lists, deques, and linked sets/maps.
*   **UTF-8 by Default (JEP 400)**: Since Java 18 (included in 21), the default charset for file I/O and other APIs is now **UTF-8**, standardizing behavior across all operating systems. Previously, it depended on the platform's locale, which could lead to subtle bugs when moving code between environments.

### ⚡ Performance and JVM Enhancements
Beyond virtual threads, Java 21 generally offers better performance and more efficient memory usage.
*   **Garbage Collection**: Both G1 and ZGC have received further optimizations since 17, reducing latency and improving throughput for memory-intensive applications.
*   **Overall Speed**: Independent benchmarks note a "notable performance jump" when moving from Java 17 to 21, with incremental gains continuing in later versions.

### ⚠️ Migration Considerations: What to Watch Out For
Upgrading from 17 to 21 is generally smooth, but you should be aware of these changes:
*   **Removed APIs**: Several deprecated APIs have been removed. Notably, `java.lang.Compiler` and `javax.management.remote.rmi.RMIIOPServerImpl` are gone, and methods like `ThreadGroup.allowThreadSuspension(boolean)` have been removed. The `SecurityManager` APIs, deprecated for removal in 17, are also removed in 21.
*   **Behavioral Changes**: Be mindful of stricter URL validation, changes in `Double/Float::toString` and `IdentityHashMap` bug fixes, and new warnings from tooling.
*   **Ecosystem Compatibility**: Ensure your frameworks (e.g., Spring Boot) and build tools support Java 21. For instance, leveraging virtual threads in Spring Boot typically requires version 3.2 or later.

### 💎 Summary: Which Should You Choose?
**Java 17 remains a perfectly solid, supported LTS** and is a fine choice for new projects that prioritize maximum ecosystem stability and don't need the new concurrency model.

However, **Java 21 is the recommended upgrade for most teams**. The combination of virtual threads (for massive scalability in I/O-bound services), finalized pattern matching (for cleaner code), and sequenced collections (for simpler data handling) delivers a compelling boost in both developer productivity and application performance. Since Java 21 is the current LTS with support extending further than 17, starting new projects on it is the most future-proof decision.



<!-- SOURCE: 1.md -->
# File: 1.md

# File: /pragraming/javaCore/java 25/1.md

Java 25 is the direct successor to Java 21, and both are **Long-Term Support (LTS)** releases. Moving from 21 to 25 isn't just a version bump; it brings a significant set of finalized language features, crucial concurrency fixes, and substantial performance improvements, often without requiring any code changes.

Here is a breakdown of the key differences to help you understand what Java 25 offers over Java 21.

### 🗓️ LTS Status and Support Timeline

Both versions are LTS, but Java 25 is the newer standard, which affects support lifecycles depending on your vendor.

*   **Java 21**: Released in September 2023. Under Oracle's timeline, commercial support is available until at least **September 2031**. OpenJDK community support typically extends to around **2029–2032**, depending on the distributor.
*   **Java 25**: Released in September 2025. As the latest LTS, it has a longer support runway. For example, some vendor distributions offer support until **2034**.

### 💻 Key Language and API Features (Finalized since Java 21)

Java 25 incorporates features that were previewed or incubated across Java 22, 23, and 24. Here are the notable additions you gain by upgrading:

*   **Unnamed Variables & Patterns (JEP 456)**: You can use an underscore (`_`) for variables you don't intend to use, such as in `catch` blocks or lambda parameters, making the intent clearer and the code cleaner.
*   **Module Import Declarations (JEP 511)**: You can now import all packages exported by a module with a single declaration, like `import java.util;`, simplifying dependency management.
*   **Compact Source Files and Instance Main Methods (JEP 512)**: This feature, part of the "on-ramp" initiative, makes it easier to write small Java programs and scripts without the boilerplate of a full class structure.
*   **Flexible Constructor Bodies (JEP 513)**: Allows statements to appear before the explicit constructor invocation (`super(...)` or `this(...)`), giving more flexibility in initialization logic.
*   **Markdown Documentation Comments (JEP 467)**: You can now write Javadoc comments using Markdown, which is often more intuitive than HTML.

### ⚡ Concurrency: Virtual Threads and Project Loom

This is arguably the most impactful area for many applications.

*   **Virtual Thread Pinning Fix**: Java 21 introduced Virtual Threads, but they had a known limitation where they could get "pinned" to their carrier thread during `synchronized` blocks, hurting scalability. **This is fixed in Java 25** (the fix was delivered via JEP 491 in JDK 24). Virtual threads are now truly production-ready for a wider range of workloads.
*   **Scoped Values (Final)**: Finalized as JEP 506, Scoped Values provide a safer and more lightweight alternative to `ThreadLocal` for sharing immutable data within a thread and its child threads.

### 🚀 Performance and JVM Improvements

Java 25 includes numerous under-the-hood optimizations that can speed up existing applications.

*   **Compact Object Headers (JEP 519)**: This reduces the object header size on 64-bit JVMs, which can lead to **5–20% heap savings** and better CPU cache utilization. Benchmarks have shown up to **22% less heap space** and **8% less CPU time** in certain workloads.
*   **Generational Shenandoah (JEP 404/490)**: A new garbage collector mode that aims to improve performance by focusing on young objects, which tend to die quickly.
*   **Region Pinning for G1 (JEP 423)**: Reduces latency in the G1 garbage collector by pinning memory regions instead of disabling garbage collection during certain operations.
*   **Overall Gains**: While results are workload-dependent, the cumulative effect of these changes can be significant. One report noted performance gains of almost **8%** in benchmarks, and another case study observed **~70% performance gains** simply by moving from JDK 21 to 25 without code changes.

### 📊 Quick Comparison Table

| Feature Area | Java 21 (LTS) | Java 25 (LTS) |
| :--- | :--- | :--- |
| **Virtual Threads** | Introduced, but had pinning issues with `synchronized`. | **Pinning issue fixed**. Production-ready for broader use. |
| **Scoped Values** | Preview feature. | **Finalized (JEP 506)**. Safer alternative to `ThreadLocal`. |
| **Object Headers** | Standard size. | **Compact Object Headers (JEP 519)**, reducing memory footprint. |
| **Language Conveniences** | Record Patterns, Pattern Matching for switch. | Adds **Unnamed Variables**, **Module Import Declarations**, **Compact Source Files**. |
| **Documentation** | HTML-based Javadoc. | **Markdown Documentation Comments (JEP 467)**. |

### 🛠️ Migration Considerations: Is It Worth Upgrading?

For most teams, **yes**.

*   **Smooth Path**: Upgrading from an existing LTS like Java 21 to Java 25 is generally a straightforward process. Since you are already on a modular codebase, the migration is often smaller than previous jumps.
*   **Primary Drivers**: The main reasons to upgrade are the **virtual thread pinning fix** (if you rely on concurrency), the **memory and performance gains** from compact object headers, and the **language features** that improve developer productivity.
*   **Tools**: Tools like **OpenRewrite** provide automated recipes to help migrate your codebase from Java 21 to 25, handling many of the necessary API and configuration changes.

In summary, Java 25 builds significantly on the foundation of Java 21. If your application uses virtual threads or is memory-sensitive, the upgrade offers concrete, measurable benefits. For others, it provides a more refined language and a longer support runway.



<!-- SOURCE: 1.md -->
# File: 1.md

# File: /pragraming/javaCore/java17/doc/1.md


<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

عالی! این یک **برنامه‌ی روزانه‌ی ۸ هفته‌ای** است که هر روز دقیقاً می‌گوید چه چیزی از Java 17 را یاد بگیری و چه مسائلی را حل کنی. فرض من این است که روزی **۱.۵ تا ۲ ساعت** وقت داری (۱ ساعت Java 17 + ۱ ساعت DSA). اگر وقت بیشتری داری، DSA را بیشتر کن.

---

## 🗓 ساختار هر روز

- **۳۰ دقیقه**: یادگیری یک ویژگی Java 17 (خواندن + کد زدن)
- **۶۰ دقیقه**: حل ۱ تا ۲ مسئله DSA با آن ویژگی
- **۱۵ دقیقه**: مرور و یادداشت‌برداری

---

## 📅 هفته ۱: پایه‌های Java 17 + آرایه و Two Pointers

| روز | Java 17 | DSA |
|---|---|---|
| شنبه | `var` و محدودیت‌هایش | Two Sum (Easy) |
| یکشنبه | Text Blocks (`"""`) | Best Time to Buy and Sell Stock (Easy) |
| دوشنبه | Records: تعریف و کاربرد | Contains Duplicate (Easy) |
| سه‌شنبه | Records: constructor فشرده، static factory | Product of Array Except Self (Medium) |
| چهارشنبه | Pattern Matching for `instanceof` | Maximum Subarray (Medium) |
| پنجشنبه | Switch Expressions (بازگشت مقدار) | Move Zeroes (Easy) |
| جمعه | مرور + بازنویسی کدهای هفته با Java 17 | مرور ۳ مسئله‌ی سخت‌تر هفته |

**تمرین عملی هفته**: یک `record` برای `Point(x, y)` بنویس و در یک مسئله‌ی Two Pointer استفاده کن.

---

## 📅 هفته ۲: Sealed + HashMap و Sliding Window

| روز | Java 17 | DSA |
|---|---|---|
| شنبه | Sealed Classes: مفهوم و کاربرد | Valid Anagram (Easy) |
| یکشنبه | Sealed + Records با هم | Group Anagrams (Medium) |
| دوشنبه | Pattern Matching for `switch` | Longest Substring Without Repeating Characters (Medium) |
| سه‌شنبه | ترکیب Sealed + Switch + Record | Longest Repeating Character Replacement (Medium) |
| چهارشنبه | `List.of`, `Map.of`, `Set.of` | Top K Frequent Elements (Medium) |
| پنجشنبه | `Optional` و `orElseThrow` | Two Sum II (Easy) |
| جمعه | مرور + بازنویسی | مرور ۳ مسئله |

**تمرین عملی هفته**: یک `sealed interface PaymentMethod` با `record Card`, `record Cash`, `record Crypto` بساز و با `switch` پردازش کن.

---

## 📅 هفته ۳: Stream + Linked List / Stack / Queue

| روز | Java 17 | DSA |
|---|---|---|
| شنبه | Stream: `map`, `filter`, `collect` | Reverse Linked List (Easy) |
| یکشنبه | Stream: `reduce`, `flatMap` | Merge Two Sorted Lists (Easy) |
| دوشنبه | Stream: `groupingBy`, `partitioningBy` | Linked List Cycle (Easy) |
| سه‌شنبه | `Collectors.toMap`, `joining` | Remove Nth Node From End (Medium) |
| چهارشنبه | Stack با `ArrayDeque` | Valid Parentheses (Easy) |
| پنجشنبه | Queue و Deque | Min Stack (Medium) |
| جمعه | مرور + بازنویسی | مرور ۳ مسئله |

**تمرین عملی هفته**: یک `Stack<T>` سفارشی با `Iterable<T>` بنویس و با Stream پیمایش کن.

---

## 📅 هفته ۴: Stream پیشرفته + Binary Search و Sorting

| روز | Java 17 | DSA |
|---|---|---|
| شنبه | `IntStream`, `range`, `rangeClosed` | Binary Search (Easy) |
| یکشنبه | Stream + parallel (مقدماتی) | Search in Rotated Sorted Array (Medium) |
| دوشنبه | `Comparator` و `thenComparing` | Find Minimum in Rotated Sorted Array (Medium) |
| سه‌شنبه | `Arrays.sort` با Comparator | Merge Intervals (Medium) |
| چهارشنبه | `Collections.sort` vs `List.sort` | Sort Colors (Medium) |
| پنجشنبه | `PriorityQueue` با Comparator سفارشی | Kth Largest Element (Medium) |
| جمعه | مرور + Mock Interview | ۲ مسئله با زمان‌سنجی |

**تمرین عملی هفته**: یک `Comparator<Employee>` بنویس که اول بر اساس دپارتمان، بعد حقوق نزولی مرتب کند.

---

## 📅 هفته ۵: Pattern Matching for switch + درخت و Graph

| روز | Java 17 | DSA |
|---|---|---|
| شنبه | Pattern Matching for switch (type patterns) | Invert Binary Tree (Easy) |
| یکشنبه | Guarded patterns (`when`) | Maximum Depth of Binary Tree (Easy) |
| دوشنبه | Null handling در switch | Same Tree (Easy) |
| سه‌شنبه | ترکیب Sealed + Pattern Matching | Binary Tree Level Order Traversal (Medium) |
| چهارشنبه | `record` برای Tree Node | Validate BST (Medium) |
| پنجشنبه | Nested patterns | Number of Islands (Medium - BFS/DFS) |
| جمعه | مرور + Mock Interview | Clone Graph (Medium) |

**تمرین عملی هفته**: یک `sealed interface Expr` با `Num`, `Add`, `Mul` بساز و یک evaluator با `switch` pattern بنویس.

---

## 📅 هفته ۶: ماژول‌ها و مهاجرت + Graph پیشرفته

| روز | Java 17 | DSA |
|---|---|---|
| شنبه | Module System (`module-info.java`) مقدماتی | Course Schedule (Medium - Topological) |
| یکشنبه | `javax` به `jakarta` (Spring Boot 3) | Pacific Atlantic Water Flow (Medium) |
| دوشنبه | چالش‌های مهاجرت 8 → 17 | Dijkstra ساده (با PriorityQueue) |
| سه‌شنبه | حذف JAXB و JAX-WS | Network Delay Time (Medium) |
| چهارشنبه | کپسوله‌سازی قوی JDK | Union-Find (پیاده‌سازی) |
| پنجشنبه | `--add-opens` و `--add-exports` | Number of Connected Components (Medium) |
| جمعه | مرور + Mock Interview | ۲ مسئله گراف |

**تمرین عملی هفته**: یک پروژه‌ی Java 8 ساده را به Java 17 مهاجرت بده (مثلاً با `jshell` تست کن).

---

## 📅 هفته ۷: JVM / GC + Dynamic Programming

| روز | Java 17 | DSA |
|---|---|---|
| شنبه | G1 GC: مفهوم و تنظیمات | Climbing Stairs (Easy) |
| یکشنبه | ZGC و تفاوت‌ها | House Robber (Medium) |
| دوشنبه | Heap, Stack, Metaspace | Coin Change (Medium) |
| سه‌شنبه | `jcmd`, `jmap`, `jstack` مقدماتی | Longest Increasing Subsequence (Medium) |
| چهارشنبه | JIT و Tiered Compilation | Longest Common Subsequence (Medium) |
| پنجشنبه | Profiling با JFR | Word Break (Medium) |
| جمعه | مرور + Mock Interview | ۲ مسئله DP با زمان‌سنجی |

**تمرین عملی هفته**: یک برنامه‌ی ساده بنویس و با `-Xlog:gc*` اجرا کن، لاگ GC را تحلیل کن.

---

## 📅 هفته ۸: مرور و Mock Interviews

| روز | Java 17 | DSA |
|---|---|---|
| شنبه | مرور Records + Sealed + Pattern Matching | Mock Interview ۱ |
| یکشنبه | مرور Stream + Optional | Mock Interview ۲ |
| دوشنبه | مرور Module + Migration | Mock Interview ۳ |
| سه‌شنبه | مرور GC + JVM | Mock Interview ۴ |
| چهارشنبه | پروژه‌ی کوچک: LRU Cache با Java 17 | Mock Interview ۵ |
| پنجشنبه | پروژه‌ی کوچک: Task Scheduler | Mock Interview ۶ |
| جمعه | مرور کل + لیست نقاط ضعف | Mock Interview ۷ |

---

## 🎯 پروژه‌های عملی در طول ۸ هفته

این‌ها را در کنار برنامه انجام بده تا Java 17 در ذهنت نهادینه شود:

1. **هفته ۱-۲**: `Shape` با Sealed + Record + Pattern Matching
2. **هفته ۳-۴**: `Employee` Analytics با Stream
3. **هفته ۵-۶**: `Expression Evaluator` با Sealed + Pattern
4. **هفته ۷-۸**: **LRU Cache** با `LinkedHashMap` سپس دستی + **Rate Limiter** با Concurrency

---

## 📌 قوانین طلایی

1. **هر روز کد بزن**، حتی ۱۵ دقیقه. خواندن تنها کافی نیست.
2. **قبل از دیدن راه‌حل، ۲۰ دقیقه تلاش کن.**
3. **هر مسئله را دو بار حل کن**: یک بار ساده، یک بار با Java 17 idiom.
4. **یادداشت بردار**: برای هر مسئله، الگو و پیچیدگی را بنویس.
5. **هفته‌ای یک Mock Interview** با خودت یا با دوستت.
6. **اگر یک روز عقب افتادی، جبران نکن؛ فقط ادامه بده.**

---

## 🧰 ابزارها

- **IDE**: IntelliJ IDEA (Community کافی است)
- **JDK**: نصب Java 17 (Temurin یا Oracle) کنار Java 8
- **Build**: Maven یا Gradle با `<release>17</release>`
- **تمرین**: LeetCode, NeetCode, Quera
- **Mock**: Pramp, Interviewing.io, یا خودت با timer

---

## ✅ چک‌لیست پایان ۸ هفته

- [ ] ۱۵+ ویژگی Java 17 را در کد استفاده کرده‌ام
- [ ] ۵۰+ مسئله DSA با Java 17 حل کرده‌ام
- [ ] حداقل ۵ Mock Interview انجام داده‌ام
- [ ] LRU Cache و Expression Evaluator را ساخته‌ام
- [ ] یک پروژه‌ی Java 8 را به Java 17 مهاجرت داده‌ام
- [ ] لاگ GC را تحلیل کرده‌ام

---

اگر بخواهی، می‌توانم:
- **هفته‌ی اول را روز‌به‌روز با کد نمونه** برایت بنویسم، یا
- یک **فایل README** بسازم که این برنامه را در Git نگه داری و تیک بزنی، یا
- برای هر ویژگی Java 17 یک **تمرین کوچک با راه‌حل** بنویسم.

کدام را می‌خواهی اول شروع کنیم؟
</div>



<!-- SOURCE: anagram.md -->
# File: anagram.md

# File: /pragraming/javaCore/java17/doc/anagram.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

### معنی Anagram (آناگرام) چیست؟

دو رشته **anagram** هم هستند اگر:

- دقیقاً **همان حروف** را داشته باشند،
- هر حرف **به همان تعداد** تکرار شده باشد،
- فقط **ترتیب حروف** فرق کند.

به عبارت ساده: اگر بتوانی با جابه‌جا کردن حروف یکی، دیگری را بسازی، آن دو آناگرام هستند.

### مثال‌ها

این دو آناگرام هستند:
</div>


```text
s = "listen"
t = "silent"
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


چون هر دو حروف `l, i, s, t, e, n` را دقیقاً یک بار دارند.

این دو هم آناگرام هستند:
</div>


```text
s = "rail safety"
t = "fairy tales"
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


اگر فاصله‌ها را نادیده بگیریم.

اما این دو آناگرام نیستند:
</div>


```text
s = "hello"
t = "world"
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


چون حروفشان یکی نیست.

و این دو هم آناگرام نیستند:
</div>


```text
s = "aab"
t = "abb"
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


چون تعداد تکرار `a` و `b` یکی نیست.

---

### شرط‌های لازم برای آناگرام بودن

1. طول دو رشته باید برابر باشد.
2. تعداد تکرار هر کاراکتر در دو رشته باید برابر باشد.

---

### الگوریتم ساده

در پایتون می‌توانی این‌طور بررسی کنی:
</div>


```python
from collections import Counter

def is_anagram(s, t):
    return Counter(s) == Counter(t)
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


یا حتی ساده‌تر:
</div>


```python
def is_anagram(s, t):
    return sorted(s) == sorted(t)
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


ولی روش `Counter` معمولاً بهتر است، چون مرتب‌سازی هزینه‌ی بیشتری دارد.

---

### مثال کامل
</div>


```python
from collections import Counter

s = "listen"
t = "silent"

print(Counter(s) == Counter(t))  # True
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


اگر بخواهی فاصله‌ها و بزرگی/کوچکی حروف مهم نباشند:
</div>


```python
def normalize(x):
    return x.replace(" ", "").lower()

def is_anagram(s, t):
    return Counter(normalize(s)) == Counter(normalize(t))
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


---

### خلاصه

**Anagram یعنی دو کلمه/رشته که حروفشان دقیقاً یکی است، فقط جایشان عوض شده.**
مثلاً:
</div>


```text
"listen"  ↔  "silent"
"abc"     ↔  "cba"
"123"     ↔  "321"
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


اگر رشته‌های `s` و `t` خودت را بفرستی، می‌توانم دقیقاً بگویم آناگرام هستند یا نه.
</div>



<!-- SOURCE: markdown.md -->
# File: markdown.md

# File: /pragraming/javaCore/java17/doc/markdown.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


# 🚀 Java 17 + DSA Journey

سفر ۸ هفته‌ای من برای تسلط بر Java 17، آماده‌سازی مصاحبه، و تقویت توانایی حل مسئله.

## 🎯 هدف
- تسلط بر Java 17 (از Java 8)
- آماده‌سازی برای مصاحبه‌های فنی
- حل سریع مسائل با الگوهای DSA

## 📅 برنامه
- [هفته ۱](./week-01/README.md) — پایه‌های Java 17 + Two Pointers
- [هفته ۲](./week-02/README.md) — Sealed + HashMap / Sliding Window
- ...

## 📊 پیشرفت
[progress.md](./progress.md)

## 🗂 ساختار
- `week-XX/` — یادداشت‌های روزانه
- `code/` — کد Java
- `mock-interviews/` — Mock Interview ها

## 🧰 ابزارها
- Java 17 (Temurin)
- IntelliJ IDEA
- Maven
- LeetCode / NeetCode

## 📌 قوانین من
1. هر روز کد می‌زنم، حتی ۱۵ دقیقه.
2. قبل از دیدن راه‌حل، ۲۰ دقیقه تلاش می‌کنم.
3. هر مسئله را دو بار حل می‌کنم: یک بار ساده، یک بار Java 17 idiom.
4. یادداشت روزانه می‌نویسم.
5. هفته‌ای یک Mock Interview.

</div>



<!-- SOURCE: template.md -->
# File: template.md

# File: /pragraming/javaCore/java17/doc/template.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
عالی! این یک قالب Markdown کامل است که می‌توانی برای هر روز استفاده کنی. پیشنهاد می‌کنم یک ریپو Git بسازی و ساختار زیر را پیاده کنی:

---

## 📁 ساختار پیشنهادی پروژه

```
java17-dsa-journey/
├── README.md
├── progress.md
├── week-01/
│   ├── day-01-var.md
│   ├── day-02-text-blocks.md
│   ├── day-03-records-1.md
│   └── ...
├── week-02/
│   └── ...
├── code/
│   ├── src/
│   │   └── main/java/...
│   └── pom.xml
└── mock-interviews/
    ├── mock-01.md
    └── ...
```

---

## 📄 قالب روزانه: `day-XX-topic.md`

```markdown
# 📅 روز XX — [عنوان موضوع]

**تاریخ:** YYYY-MM-DD
**زمان صرف‌شده:** ___ دقیقه
**حالت روحی:** 😀 / 😐 / 😞
**هفته:** [شماره هفته]

---

## 🎓 بخش Java 17

### موضوع امروز
[نام ویژگی — مثلاً `var`]

### خلاصه‌ی مفهوم
> در ۲-۳ خط توضیح بده که این ویژگی چیست و چه مشکلی را حل می‌کند.

### نکات کلیدی
- نکته ۱
- نکته ۲
- نکته ۳

### کد نمونه (خودم نوشتم)
```java
// کد را اینجا بگذار
```

### اشتباهات رایج
- اشتباه ۱: ...
- اشتباه ۲: ...

### سؤال مصاحبه‌ای مرتبط
> [سؤالی که ممکن است در مصاحبه پرسیده شود]

**پاسخ من:**
...

### منابعی که خواندم
- [ ] Baeldung: ...
- [ ] Oracle Docs: ...
- [ ] ویدیو: ...

---

## 🧩 بخش DSA

### مسئله‌ی امروز
**نام:** [مثلاً Two Sum]
**لینک:** [LeetCode URL]
**سطح:** Easy / Medium / Hard

### صورت مسئله (به زبان خودم)
> صورت مسئله را با کلمات خودت بازنویسی کن. این کار فهم را عمیق می‌کند.

### رویکرد اولیه‌ی من (قبل از حل)
- ایده: ...
- پیچیدگی تخمینی: O(?) زمان، O(?) فضا
- الگو: ...

### راه‌حل نهایی (با Java 17)
```java
public int[] twoSum(int[] nums, int target) {
    // کد
}
```

### تحلیل پیچیدگی
- **زمان:** O(?)
- **فضا:** O(?)
- **توضیح:** ...

### Edge Cases که چک کردم
- [ ] آرایه خالی
- [ ] یک عنصر
- [ ] عناصر تکراری
- [ ] مقادیر منفی
- [ ] سرریز (overflow)

### زمان‌سنجی
- **شروع:** HH:MM
- **پایان:** HH:MM
- **مدت:** ___ دقیقه
- **آیا در زمان هدف بودم؟** ✅ / ❌

### درس‌هایی که گرفتم
- ...
- ...

### آیا با Java 17 idioms بازنویسی کردم؟
- [ ] بله
- [ ] خیر — چرا: ...

---

## 🎯 پروژه / تمرین عملی

**توضیح:** [مثلاً یک record Shape ساختم]
**کد:**
```java
// کد پروژه
```
**چه چیزی یاد گرفتم؟**
- ...

---

## 📝 بازتاب روزانه

### چه چیزی خوب پیش رفت؟
- ...

### چه چیزی سخت بود؟
- ...

### چه چیزی را باید مرور کنم؟
- ...

### یک نکته برای خودم در آینده
> ...

---

## ✅ چک‌لیست پایان روز

- [ ] ۳۰ دقیقه Java 17 خواندم
- [ ] ۶۰ دقیقه DSA حل کردم
- [ ] کد را در Git commit کردم
- [ ] یادداشت را کامل کردم
- [ ] فردا را برنامه‌ریزی کردم

---

## 🔗 لینک‌های مرتبط
- روز قبل: [day-XX-1](./day-XX-1.md)
- روز بعد: [day-XX+1](./day-XX+1.md)
- هفته: [week-XX](../week-XX/README.md)
```

---

## 📄 قالب هفتگی: `week-XX/README.md`

```markdown
# 📆 هفته XX — [عنوان هفته]

**تاریخ شروع:** YYYY-MM-DD
**تاریخ پایان:** YYYY-MM-DD

## 🎯 اهداف هفته
- [ ] هدف ۱
- [ ] هدف ۲
- [ ] هدف ۳

## 📚 موضوعات Java 17
- [ ] `var`
- [ ] Text Blocks
- [ ] Records
- [ ] ...

## 🧩 مسائل DSA
- [ ] Two Sum
- [ ] Best Time to Buy and Sell Stock
- [ ] ...

## 🎁 پروژه‌ی هفته
[توضیح پروژه]

## 📊 آمار هفته
| روز | Java 17 | DSA | زمان | حالت |
|---|---|---|---|---|
| ۱ | var | Two Sum | ۹۰ | 😀 |
| ۲ | Text Blocks | Stock | ۷۵ | 😐 |
| ... | ... | ... | ... | ... |

**مجموع زمان:** ___ ساعت
**تعداد مسائل حل‌شده:** ___
**نکته‌ی مهم هفته:** ...

## 🔄 مرور هفته
### چه چیزی خوب بود؟
### چه چیزی نه؟
### هفته‌ی بعد چه تغییری می‌دهم؟
```

---

## 📄 فایل پیشرفت کلی: `progress.md`

```markdown
# 📊 پیشرفت کلی — سفر Java 17 + DSA

**شروع:** YYYY-MM-DD
**هدف:** آماده‌سازی مصاحبه + تسلط بر Java 17

## 🎯 اهداف بلندمدت
- [ ] تسلط بر ۱۵+ ویژگی Java 17
- [ ] حل ۵۰+ مسئله DSA
- [ ] ۵+ Mock Interview
- [ ] پروژه LRU Cache
- [ ] پروژه Rate Limiter
- [ ] مهاجرت یک پروژه از Java 8 به 17

## 📈 آمار کلی

| هفته | Java 17 | DSA | Mock | زمان کل | وضعیت |
|---|---|---|---|---|---|
| ۱ | ✅ | ۷ | ۱ | ۱۰.۵h | ✅ |
| ۲ | ⏳ | ۰ | ۰ | ۰ | ⏳ |
| ۳ | ⬜ | ۰ | ۰ | ۰ | ⬜ |
| ۴ | ⬜ | ۰ | ۰ | ۰ | ⬜ |
| ۵ | ⬜ | ۰ | ۰ | ۰ | ⬜ |
| ۶ | ⬜ | ۰ | ۰ | ۰ | ⬜ |
| ۷ | ⬜ | ۰ | ۰ | ۰ | ⬜ |
| ۸ | ⬜ | ۰ | ۰ | ۰ | ⬜ |

## 🧠 الگوهای DSA که مسلط شدم
- [x] Two Pointers
- [x] Sliding Window
- [ ] Fast & Slow Pointers
- [ ] HashMap / HashSet
- [ ] Binary Search
- [ ] Heap / PriorityQueue
- [ ] Backtracking
- [ ] BFS / DFS
- [ ] Dynamic Programming
- [ ] Greedy
- [ ] Trie
- [ ] Union-Find

## 📚 ویژگی‌های Java 17 که مسلط شدم
- [x] `var`
- [x] Text Blocks
- [x] Records
- [x] Pattern Matching for `instanceof`
- [x] Switch Expressions
- [ ] Sealed Classes
- [ ] Pattern Matching for `switch`
- [ ] Stream API پیشرفته
- [ ] Optional
- [ ] Module System
- [ ] G1 GC / ZGC
- [ ] JVM Tuning

## 🏆 دستاوردها
- [ ] اولین Mock Interview
- [ ] اولین مسئله Hard
- [ ] اولین پروژه‌ی Java 17
- [ ] مهاجرت موفق یک پروژه

## 🚧 چالش‌ها و راه‌حل‌ها
| چالش | راه‌حل |
|---|---|
| ... | ... |
```

---

## 📄 قالب Mock Interview: `mock-interviews/mock-XX.md`

```markdown
# 🎤 Mock Interview XX

**تاریخ:** YYYY-MM-DD
**مسئله:** [نام]
**سطح:** Easy / Medium / Hard
**مدت هدف:** ۳۰ / ۴۵ دقیقه
**مدت واقعی:** ___ دقیقه

## 🎯 سؤال
[صورت مسئله]

## 🗣 رویکرد من (روی کاغذ)
1. ...
2. ...
3. ...

## 💻 کد نهایی
```java
// کد
```

## 🧪 تست‌هایی که اجرا کردم
- [ ] Test 1: ...
- [ ] Test 2: ...

## 📊 ارزیابی خودم
| معیار | امتیاز (۱-۵) | یادداشت |
|---|---|---|
| فهم مسئله | | |
| رویکرد | | |
| کد | | |
| تست | | |
| ارتباط | | |

## 🎓 درس‌ها
- ...
- ...

## 🔁 اگر دوباره بود، چه می‌کردم؟
- ...
```

---

## 📄 قالب README اصلی پروژه

```markdown
# 🚀 Java 17 + DSA Journey

سفر ۸ هفته‌ای من برای تسلط بر Java 17، آماده‌سازی مصاحبه، و تقویت توانایی حل مسئله.

## 🎯 هدف
- تسلط بر Java 17 (از Java 8)
- آماده‌سازی برای مصاحبه‌های فنی
- حل سریع مسائل با الگوهای DSA

## 📅 برنامه
- [هفته ۱](./week-01/README.md) — پایه‌های Java 17 + Two Pointers
- [هفته ۲](./week-02/README.md) — Sealed + HashMap / Sliding Window
- ...

## 📊 پیشرفت
[progress.md](./progress.md)

## 🗂 ساختار
- `week-XX/` — یادداشت‌های روزانه
- `code/` — کد Java
- `mock-interviews/` — Mock Interview ها

## 🧰 ابزارها
- Java 17 (Temurin)
- IntelliJ IDEA
- Maven
- LeetCode / NeetCode

## 📌 قوانین من
1. هر روز کد می‌زنم، حتی ۱۵ دقیقه.
2. قبل از دیدن راه‌حل، ۲۰ دقیقه تلاش می‌کنم.
3. هر مسئله را دو بار حل می‌کنم: یک بار ساده، یک بار Java 17 idiom.
4. یادداشت روزانه می‌نویسم.
5. هفته‌ای یک Mock Interview.
```

---

## 💡 نکات استفاده

1. **هر روز یک فایل**: `week-XX/day-YY-topic.md`
2. **Git commit روزانه**: پیام مثل `day 01: var + two sum`
3. **پروژه‌ی Maven ساده** برای کدها:
```xml
<properties>
    <maven.compiler.release>17</maven.compiler.release>
</properties>
```
4. **از `jshell` استفاده کن** برای تست سریع Java 17:
```bash
jshell --enable-preview
```
5. **در پایان هفته**، `progress.md` را آپدیت کن.

---

## 🎁 نکته‌ی طلایی

اگر این قالب را جدی بگیری، در پایان ۸ هفته یک **پورتفولیوی واقعی** از یادگیری‌ات داری که:
- در مصاحبه می‌توانی نشانش بدهی
- برای مرور سریع عالیه
- به دیگران هم می‌توانی آموزش بدهی

می‌خواهی **هفته‌ی دوم** را با همین سطح جزئیات بنویسم، یا اول این قالب را در Git راه‌اندازی کنی و بعد برویم سراغ ادامه؟

</div>



<!-- SOURCE: week1.md -->
# File: week1.md

# File: /pragraming/javaCore/java17/doc/week1.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
باشه، پس از **هفته‌ی اول** شروع می‌کنیم و روز‌به‌روز با کد نمونه پیش می‌رویم. هدف این هفته این است که با `var`, Text Blocks, Records, Pattern Matching for `instanceof`, و Switch Expressions راحت شوی و همزمان ۷ مسئله‌ی آرایه/Two Pointers را با سبک Java 17 حل کنی.

---

## 📅 هفته ۱ — روز ۱: `var`

### 🎓 بخش Java 17 (۳۰ دقیقه)

`var` یک **Local Variable Type Inference** است، نه داینامیک تایپینگ. کامپایلر نوع را از سمت راست استنتاج می‌کند و بعد از آن نوع ثابت است.

**کجا مجاز است:**
</div>

```java
var name = "Ali";                  // String
var list = new ArrayList<String>(); // ArrayList<String>
var map = new HashMap<String, Integer>();
for (var entry : map.entrySet()) { ... }
try (var reader = new BufferedReader(...)) { ... }
```

**کجا مجاز نیست:**
```java
var x;                    // ❌ بدون مقدار اولیه
var y = null;             // ❌ نوع قابل استنتاج نیست
class Foo { var field; }  // ❌ فیلد کلاس
void m(var p) {}          // ❌ پارامتر متد
var f() { return 1; }     // ❌ نوع بازگشتی
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
**نکته‌ی مصاحبه:** `var` نوع را در **compile-time** استنتاج می‌کند؛ پس `var x = 1; x = "hi";` کامپایل نمی‌شود. این سؤال خیلی رایج است.

### 🧩 بخش DSA (۶۰ دقیقه) — Two Sum

**مسئله:** آرایه‌ی `nums` و عدد `target` داده شده. دو ایندکسی را برگردان که جمعشان `target` شود.

**راه‌حل با Java 17:**

</div>


```java
public int[] twoSum(int[] nums, int target) {
    var seen = new HashMap<Integer, Integer>(); // value -> index
    for (var i = 0; i < nums.length; i++) {
        var complement = target - nums[i];
        if (seen.containsKey(complement)) {
            return new int[]{seen.get(complement), i};
        }
        seen.put(nums[i], i);
    }
    return new int[]{};
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
- **پیچیدگی:** زمان O(n)، فضا O(n)
- **الگو:** Hash Map
- **Edge cases:** آرایه‌ی خالی، دو عنصر یکسان، جواب در انتها

### ✍️ تمرین
همین مسئله را یک بار دیگر بنویس ولی این بار از `record` استفاده نکن (چون هنوز یاد نگرفته‌ای) و با `var` تمیز نگهش دار.

---

## 📅 روز ۲: Text Blocks

### 🎓 بخش Java 17 (۳۰ دقیقه)

Text Block یک رشته‌ی چندخطی است که با `"""` شروع و تمام می‌شود.

</div>

```java
var json = """
        {
          "name": "Ali",
          "age": 30
        }
        """;
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
**قوانین:**
- باید بعد از `"""` یک خط جدید باشد.
- فاصله‌ی ابتدایی مشترک حذف می‌شود (incidental whitespace).
- `\` در انتهای خط یعنی بدون newline.
- `\s` یعنی فاصله‌ی اجباری.

**مثال کاربردی:**
</div>

```java
var query = """
        SELECT id, name
        FROM users
        WHERE age > %d
        ORDER BY name
        """.formatted(18);
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
**نکته‌ی مصاحبه:** Text Block یک `String` معمولی است، فقط سینتکس راحت‌تر است. `String` در جاوا immutable است، پس هر Text Block هم immutable است.

### 🧩 بخش DSA (۶۰ دقیقه) — Best Time to Buy and Sell Stock

**مسئله:** آرایه‌ی قیمت‌ها. یک بار بخر و یک بار بعدش بفروش. بیشترین سود را برگردان.

**راه‌حل:**
</div>

```java
public int maxProfit(int[] prices) {
    var minPrice = Integer.MAX_VALUE;
    var maxProfit = 0;
    for (var price : prices) {
        if (price < minPrice) {
            minPrice = price;
        } else {
            maxProfit = Math.max(maxProfit, price - minPrice);
        }
    }
    return maxProfit;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** Greedy / One Pass
- **Edge cases:** آرایه‌ی نزولی (سود صفر)، یک عنصر

### ✍️ تمرین
یک `record Report(String title, String body)` بساز که `body` را با Text Block پرش کنی و در `toString` چاپ کنی.

---

## 📅 روز ۳: Records (بخش ۱)

### 🎓 بخش Java 17 (۳۰ دقیقه)

`record` یک کلاس **immutable** است که فقط داده نگه می‌دارد. کامپایلر خودش `constructor`, `accessor`, `equals`, `hashCode`, `toString` را می‌سازد.
</div>

```java
public record Point(int x, int y) {}

var p = new Point(3, 5);
System.out.println(p.x());       // 3
System.out.println(p);           // Point[x=3, y=5]
System.out.println(p.equals(new Point(3, 5))); // true
```

**محدودیت‌ها:**
- نمی‌تواند `extends` کند (ولی `implements` می‌تواند).
- فیلدها `final` هستند.
- نمی‌توانی فیلد اضافه اضافه کنی.
- می‌توانی متد اضافه کنی، متد static، و constructor سفارشی.

**نکته‌ی مصاحبه:** Records به‌طور خودکار `final` هستند و برای DTO و value object عالی‌اند. در مصاحبه‌ها وقتی state کوچک و immutable داری، از `record` استفاده کن.

### 🧩 بخش DSA (۶۰ دقیقه) — Contains Duplicate

**مسئله:** آیا آرایه عنصر تکراری دارد؟
</div>

```java
public boolean containsDuplicate(int[] nums) {
    var seen = new HashSet<Integer>();
    for (var n : nums) {
        if (!seen.add(n)) return true;
    }
    return false;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
- **پیچیدگی:** زمان O(n)، فضا O(n)
- **الگو:** HashSet
- **نکته:** `Set.add` اگر عنصر تکراری باشد `false` برمی‌گرداند — یک trick تمیز.

### ✍️ تمرین
یک `record Range(int start, int end)` بساز با یک متد `boolean contains(int n)`.

---

## 📅 روز ۴: Records (بخش ۲) — Constructor فشرده

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Compact Constructor** برای اعتبارسنجی یا نرمال‌سازی:

</div>

```java
public record Range(int start, int end) {
    public Range {
        if (start > end) {
            throw new IllegalArgumentException("start > end");
        }
    }
}
```

**Static Factory:**
```java
public record Point(int x, int y) {
    public static Point origin() { return new Point(0, 0); }
    public Point translate(int dx, int dy) { return new Point(x + dx, y + dy); }
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
**نکته‌ی مصاحبه:** در `record` نمی‌توانی فیلد mutable اضافه کنی. اگر state متغیر می‌خواهی، `record` انتخاب درستی نیست.

### 🧩 بخش DSA (۶۰ دقیقه) — Product of Array Except Self

**مسئله:** آرایه‌ی `nums`. آرایه‌ای برگردان که هر عنصرش حاصل‌ضرب همه‌ی عناصر به‌جز خودش باشد. بدون تقسیم و در O(n).
</div>

```java
public int[] productExceptSelf(int[] nums) {
    var n = nums.length;
    var result = new int[n];
    result[0] = 1;
    for (var i = 1; i < n; i++) {
        result[i] = result[i - 1] * nums[i - 1];
    }
    var right = 1;
    for (var i = n - 1; i >= 0; i--) {
        result[i] *= right;
        right *= nums[i];
    }
    return result;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
- **پیچیدگی:** زمان O(n)، فضا O(1) (به‌جز آرایه‌ی خروجی)
- **الگو:** Prefix/Suffix Product

### ✍️ تمرین
یک `record Matrix(int[][] data)` بساز و در constructor فشرده چک کن که همه‌ی سطرها طول یکسان داشته باشند.

---

## 📅 روز ۵: Pattern Matching for `instanceof`

### 🎓 بخش Java 17 (۳۰ دقیقه)

**قبل (Java 8):**
</div>

```java
if (obj instanceof String) {
    String s = (String) obj;
    System.out.println(s.length());
}
```

**حالا (Java 16+):**
```java
if (obj instanceof String s) {
    System.out.println(s.length());
}
```

**با شرط:**
```java
if (obj instanceof String s && s.length() > 5) {
    System.out.println(s.toUpperCase());
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
**نکته‌ی مصاحبه:** این pattern flow-sensitive است؛ یعنی `s` فقط داخل بلاکی که شرط true است قابل استفاده است. این را با `&&` و `||` می‌توانی کنترل کنی.

### 🧩 بخش DSA (۶۰ دقیقه) — Maximum Subarray (Kadane)

**مسئله:** بزرگ‌ترین مجموع زیرآرایه‌ی پیوسته را برگردان.
</div>

```java
public int maxSubArray(int[] nums) {
    var maxEndingHere = nums[0];
    var maxSoFar = nums[0];
    for (var i = 1; i < nums.length; i++) {
        maxEndingHere = Math.max(nums[i], maxEndingHere + nums[i]);
        maxSoFar = Math.max(maxSoFar, maxEndingHere);
    }
    return maxSoFar;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** Kadane / DP ساده

### ✍️ تمرین
یک متد بنویس که `Object` می‌گیرد و اگر `Integer` بود مربعش را، اگر `String` بود طولش را، وگرنه `-1` برگرداند. با `instanceof` pattern بنویس.

---

## 📅 روز ۶: Switch Expressions

### 🎓 بخش Java 17 (۳۰ دقیقه)
</div>

**قبل:**
```java
String dayType;
switch (day) {
    case MONDAY:
    case TUESDAY:
        dayType = "Weekday";
        break;
    default:
        dayType = "Other";
}
```

**حالا:**
```java
var dayType = switch (day) {
    case MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY -> "Weekday";
    case SATURDAY, SUNDAY -> "Weekend";
};
```

**با بلاک و `yield`:**
```java
var result = switch (x) {
    case 1 -> "one";
    case 2 -> {
        var doubled = x * 2;
        yield "two (" + doubled + ")";
    }
    default -> "many";
};
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
**نکته‌ی مصاحبه:** `switch` expression باید **exhaustive** باشد (یا `default` داشته باشد یا همه‌ی حالت‌ها پوشش داده شوند). این با enum و sealed خیلی خوب کار می‌کند.

### 🧩 بخش DSA (۶۰ دقیقه) — Move Zeroes

**مسئله:** همه‌ی صفرها را به انتهای آرایه منتقل کن، ترتیب بقیه حفظ شود، in-place.

</div>

```java
public void moveZeroes(int[] nums) {
    var insertPos = 0;
    for (var n : nums) {
        if (n != 0) {
            nums[insertPos++] = n;
        }
    }
    while (insertPos < nums.length) {
        nums[insertPos++] = 0;
    }
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">
- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** Two Pointers

### ✍️ تمرین
یک enum `Season` بساز و با `switch` expression تعداد روزهای هر فصل را برگردان.

---

## 📅 روز ۷: مرور + بازنویسی

### 🎯 کارهای امروز

1. **مرور Java 17**: همه‌ی کدهای هفته را باز کن و یک بار دیگر بخوان. کدام‌ها را راحت یاد گرفتی و کدام‌ها سخت؟
2. **بازنویسی DSA**: سه مسئله‌ی زیر را دوباره حل کن، این بار بدون نگاه کردن به راه‌حل:
    - Maximum Subarray
    - Product of Array Except Self
    - Move Zeroes
3. **Mock Interview کوچک**: با تایمر ۳۰ دقیقه، یک مسئله‌ی جدید (مثلاً Two Sum II) را حل کن و صدایت را ضبط کن که چطور فکر می‌کنی.
4. **پروژه‌ی هفته**: یک `record Shape` بساز که `sealed interface` باشد و با `switch` expression محیط و مساحت را حساب کن.

### 📝 چک‌لیست پایان هفته

- [ ] `var` را در ۵ جای مختلف استفاده کرده‌ام
- [ ] Text Block را در یک برنامه‌ی واقعی استفاده کرده‌ام
- [ ] حداقل ۳ `record` ساخته‌ام (با compact constructor)
- [ ] `instanceof` pattern را در کد استفاده کرده‌ام
- [ ] `switch` expression نوشته‌ام
- [ ] ۷ مسئله‌ی DSA را حل کرده‌ام
- [ ] ۱ Mock Interview انجام داده‌ام

---

## 💡 نکات مهم برای ادامه

- **هر روز کد بزن**، حتی اگر ۱۵ دقیقه. بدون کد، یادگیری Java 17 فراموش می‌شود.
- **قبل از دیدن راه‌حل، ۲۰ دقیقه تلاش کن.** این سخت‌ترین ولی مفیدترین بخش است.
- **یادداشت بردار**: برای هر مسئله، الگو + پیچیدگی + edge caseها را در یک فایل Markdown بنویس.
- **هفته‌ی بعد** روی `Sealed`, `Switch Pattern Matching`, و `HashMap/Sliding Window` تمرکز داریم.

---

اگر خواستی، می‌توانم:
- **هفته‌ی دوم** را هم با همین سطح جزئیات بنویسم، یا
- یک **قالب Markdown** برای یادداشت‌هایت بسازم که هر روز پر کنی، یا
- یک **پروژه‌ی کوچک هفتگی** طراحی کنم که همه‌ی مفاهیم هفته را ترکیب کند.

کدام را اول شروع کنیم؟

</div>



<!-- SOURCE: week2.md -->
# File: week2.md

# File: /pragraming/javaCore/java17/doc/week2.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


عالی! هفته‌ی دوم روی **Sealed Classes**, **Pattern Matching for `switch`**, و **HashMap / Sliding Window** تمرکز دارد. این هفته نقطه‌ی اوج Java 17 است چون Sealed + Pattern Matching + Records یک trio قدرتمند می‌سازند که در مصاحبه‌ها خیلی دیده می‌شود.

---

## 📅 هفته ۲ — روز ۱: Sealed Classes (مقدمه)

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Sealed Class** به تو اجازه می‌دهد کنترل کنی چه کلاس‌هایی می‌توانند از آن ارث‌بری کنند. این یک انقلاب در طراحی domain model است.

**سینتکس:**
</div>


```java
public sealed class Shape permits Circle, Rectangle, Triangle {}

public final class Circle extends Shape {}
public final class Rectangle extends Shape {}
public final class Triangle extends Shape {}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**سه حالت برای زیرکلاس‌ها:**
- `final` — دیگر کسی نمی‌تواند ارث‌بری کند
- `sealed` — خودش هم محدود است
- `non-sealed` — باز می‌شود (برای کتابخانه‌های third-party)

**نکته‌ی مهم:** زیرکلاس‌ها باید در **همان ماژول/پکیج** باشند (اگر unnamed module باشد، همان پکیج).

**چرا مهم است؟**
- exhaustive checking در `switch`
- مدل‌سازی دقیق‌تر domain
- جلوگیری از ارث‌بری ناخواسته
- مکمل عالی برای Records

**مثال کاربردی:**
</div>


```java
public sealed interface PaymentMethod permits Card, Cash, Crypto {}

public record Card(String number, String cvv) implements PaymentMethod {}
public record Cash(double amount) implements PaymentMethod {}
public record Crypto(String wallet, double amount) implements PaymentMethod {}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکته‌ی مصاحبه:** Sealed + Record + Pattern Matching = replacement برای Visitor Pattern و `enum` های سنگین.

### 🧩 بخش DSA (۶۰ دقیقه) — Valid Anagram

**مسئله:** دو رشته‌ی `s` و `t` داده شده. آیا anagram یکدیگرند؟

**راه‌حل ۱ — شمارش با آرایه:**
</div>


```java
public boolean isAnagram(String s, String t) {
    if (s.length() != t.length()) return false;
    var count = new int[26];
    for (var i = 0; i < s.length(); i++) {
        count[s.charAt(i) - 'a']++;
        count[t.charAt(i) - 'a']--;
    }
    for (var c : count) if (c != 0) return false;
    return true;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**راه‌حل ۲ — HashMap (برای یونیکد):**
</div>


```java
public boolean isAnagram(String s, String t) {
    if (s.length() != t.length()) return false;
    var freq = new HashMap<Character, Integer>();
    for (var c : s.toCharArray()) freq.merge(c, 1, Integer::sum);
    for (var c : t.toCharArray()) {
        var v = freq.get(c);
        if (v == null || v == 0) return false;
        freq.put(c, v - 1);
    }
    return true;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">




- **پیچیدگی:** زمان O(n)، فضا O(1) یا O(k)
- **الگو:** Frequency Count

### ✍️ تمرین
یک `sealed interface Shape` با `record Circle`, `record Square` بساز. در `main` یک `List<Shape>` بساز و هر کدام را چاپ کن.

---

## 📅 روز ۲: Sealed + Records با هم

### 🎓 بخش Java 17 (۳۰ دقیقه)

**ترکیب Sealed + Record** یک الگوی idiomatic است:
</div>


```java
public sealed interface Expr permits Num, Add, Mul, Neg {}

public record Num(double value) implements Expr {}
public record Add(Expr left, Expr right) implements Expr {}
public record Mul(Expr left, Expr right) implements Expr {}
public record Neg(Expr operand) implements Expr {}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">



**چرا عالی است؟**
- `record` برای داده‌ی immutable
- `sealed` برای محدود کردن حالت‌ها
- کامپایلر می‌داند همه‌ی حالت‌ها را دیده
- `switch` بدون `default` کار می‌کند (اگر exhaustive باشد)

**نکته:** `record` خودش `final` است، پس `permits` نیازی به `final` اضافی ندارد.

**مثال: ارزیابی expression**
</div>


```java
public double eval(Expr e) {
    return switch (e) {
        case Num n -> n.value();
        case Add a -> eval(a.left()) + eval(a.right());
        case Mul m -> eval(m.left()) * eval(m.right());
        case Neg n -> -eval(n.operand());
    };
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


هیچ `default` لازم نیست — این قدرت Sealed + Pattern Matching است.

### 🧩 بخش DSA (۶۰ دقیقه) — Group Anagrams

**مسئله:** آرایه‌ای از رشته‌ها. آن‌ها را به گروه‌های anagram تقسیم کن.

**راه‌حل — HashMap با کلید مرتب‌شده:**
</div>


```java
public List<List<String>> groupAnagrams(String[] strs) {
    var map = new HashMap<String, List<String>>();
    for (var s : strs) {
        var chars = s.toCharArray();
        Arrays.sort(chars);
        var key = new String(chars);
        map.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
    }
    return new ArrayList<>(map.values());
}
```

**راه‌حل پیشرفته — کلید شمارشی (سریع‌تر):**
```java
public List<List<String>> groupAnagrams(String[] strs) {
    var map = new HashMap<String, List<String>>();
    for (var s : strs) {
        var count = new int[26];
        for (var c : s.toCharArray()) count[c - 'a']++;
        var key = Arrays.toString(count);
        map.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
    }
    return new ArrayList<>(map.values());
}
```

- **پیچیدگی:** زمان O(n·k) (با شمارش)، فضا O(n·k)
- **الگو:** HashMap + Canonical Key

### ✍️ تمرین
یک `sealed interface Json` با `record JsonString`, `record JsonNumber`, `record JsonBool`, `record JsonNull`, `record JsonArray`, `record JsonObject` بساز.

---

## 📅 روز ۳: Pattern Matching for `switch`

### 🎓 بخش Java 17 (۳۰ دقیقه)

**قبل (Java 8):**
```java
double area(Shape s) {
    if (s instanceof Circle) {
        Circle c = (Circle) s;
        return Math.PI * c.radius() * c.radius();
    } else if (s instanceof Rectangle) {
        Rectangle r = (Rectangle) s;
        return r.width() * r.height();
    }
    throw new IllegalArgumentException();
}
```

**حالا (Java 17 preview، Java 21 stable):**
```java
double area(Shape s) {
    return switch (s) {
        case Circle c -> Math.PI * c.radius() * c.radius();
        case Rectangle r -> r.width() * r.height();
        case Triangle t -> 0.5 * t.base() * t.height();
    };
}
```

**انواع pattern:**
```java
// Type pattern
case Circle c -> ...

// Guarded pattern (با when)
case Circle c when c.radius() > 10 -> "big circle";
case Circle c -> "small circle";

// Null handling (Java 21)
case null -> "null!";

// Constant
case Integer i when i == 0 -> "zero";
```

**نکته‌ی مهم:** در Java 17 این ویژگی **preview** است و باید با `--enable-preview` کامپایل شود. در Java 21 رسماً stable شد. اگر مصاحبه‌ات Java 17 است، بگو که با آن آشنا هستی و در Java 21 کامل شده.

**Exhaustiveness:** اگر selector از نوع sealed باشد و همه‌ی زیرکلاس‌ها پوشش داده شوند، `default` لازم نیست.

### 🧩 بخش DSA (۶۰ دقیقه) — Longest Substring Without Repeating Characters

**مسئله:** طولانی‌ترین زیررشته‌ی بدون کاراکتر تکراری را برگردان.

**راه‌حل — Sliding Window + HashMap:**
```java
public int lengthOfLongestSubstring(String s) {
    var lastSeen = new HashMap<Character, Integer>();
    var maxLen = 0;
    var left = 0;
    for (var right = 0; right < s.length(); right++) {
        var c = s.charAt(right);
        if (lastSeen.containsKey(c) && lastSeen.get(c) >= left) {
            left = lastSeen.get(c) + 1;
        }
        lastSeen.put(c, right);
        maxLen = Math.max(maxLen, right - left + 1);
    }
    return maxLen;
}
```

**راه‌حل بهینه — آرایه برای ASCII:**
```java
public int lengthOfLongestSubstring(String s) {
    var lastSeen = new int[128];
    Arrays.fill(lastSeen, -1);
    var maxLen = 0;
    var left = 0;
    for (var right = 0; right < s.length(); right++) {
        var c = s.charAt(right);
        if (lastSeen[c] >= left) {
            left = lastSeen[c] + 1;
        }
        lastSeen[c] = right;
        maxLen = Math.max(maxLen, right - left + 1);
    }
    return maxLen;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(min(n, alphabet))
- **الگو:** Sliding Window + HashMap/Array

**Edge cases:**
- رشته خالی
- همه کاراکترها یکسان
- همه کاراکترها متفاوت

### ✍️ تمرین
متد `area(Shape)` را با `switch` pattern بنویس. اگر JDK 17 داری، با `--enable-preview` کامپایل کن.

---

## 📅 روز ۴: Sealed + Switch + Record (ترکیب کامل)

### 🎓 بخش Java 17 (۳۰ دقیقه)

**الگوی کامل:** Sealed + Record + Pattern Matching

```java
public sealed interface Result<T> permits Success, Failure {}

public record Success<T>(T value) implements Result<T> {}
public record Failure<T>(String error) implements Result<T> {}

public <T> T unwrap(Result<T> result) {
    return switch (result) {
        case Success<T> s -> s.value();
        case Failure<T> f -> throw new RuntimeException(f.error());
    };
}
```

**مزایا:**
- کامپایلر مطمئن می‌شود همه‌ی حالت‌ها پوشش داده شده
- generic type inference عالی کار می‌کند
- جایگزین `Optional` و `Either` می‌شود

**نکته‌ی مصاحبه:** این الگو در طراحی APIهای مدرن (Result, Either, State Machine) خیلی رایج است. اگر بتوانی در مصاحبه نشان بدهی، امتیاز بزرگی می‌گیری.

### 🧩 بخش DSA (۶۰ دقیقه) — Longest Repeating Character Replacement

**مسئله:** رشته‌ی `s` و عدد `k`. می‌توانی حداکثر `k` کاراکتر را عوض کنی. طولانی‌ترین زیررشته‌ی با کاراکتر یکسان را برگردان.

**راه‌حل — Sliding Window:**
```java
public int characterReplacement(String s, int k) {
    var count = new int[26];
    var left = 0;
    var maxCount = 0;
    var maxLen = 0;
    for (var right = 0; right < s.length(); right++) {
        count[s.charAt(right) - 'A']++;
        maxCount = Math.max(maxCount, count[s.charAt(right) - 'A']);
        // پنجره نامعتبر: (طول - maxCount) > k
        while ((right - left + 1) - maxCount > k) {
            count[s.charAt(left) - 'A']--;
            left++;
        }
        maxLen = Math.max(maxLen, right - left + 1);
    }
    return maxLen;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** Sliding Window با frequency

**نکته‌ی کلیدی:** در این مسئله، `maxCount` را هرگز کاهش نمی‌دهیم — این یک trick معروف است که در مصاحبه توضیحش را بدهی، امتیاز می‌گیری.

### ✍️ تمرین
یک `sealed interface Tree` با `record Leaf`, `record Node` بساز و یک متد `int sum(Tree)` با `switch` pattern بنویس.

---

## 📅 روز ۵: `List.of`, `Map.of`, `Set.of`

### 🎓 بخش Java 17 (۳۰ دقیقه)

**کارخانه‌های Collection (از Java 9):**
```java
var list = List.of(1, 2, 3);              // immutable
var map = Map.of("a", 1, "b", 2);         // immutable
var set = Set.of(1, 2, 3);                // immutable
var mapOfEntries = Map.ofEntries(
    Map.entry("a", 1),
    Map.entry("b", 2)
);
```

**ویژگی‌ها:**
- **Immutable** — هر تغییر `UnsupportedOperationException` می‌دهد
- **Null-hostile** — `null` را قبول نمی‌کند
- **Compact** — پیاده‌سازی بهینه
- **Random iteration order** برای Set و Map

**تفاوت با `Arrays.asList`:**
```java
var a = Arrays.asList(1, 2, 3); // fixed-size, قابل set
var b = List.of(1, 2, 3);        // immutable کامل
```

**نکته‌ی مصاحبه:** `List.of` برای داده‌های ثابت (constant lists) عالی است. برای داده‌های متغیر، `new ArrayList<>(List.of(...))` بساز.

**متدهای مفید Java 8+:**
```java
map.getOrDefault(key, 0);
map.putIfAbsent(key, value);
map.computeIfAbsent(key, k -> new ArrayList<>());
map.merge(key, 1, Integer::sum);
list.removeIf(x -> x < 0);
```

### 🧩 بخش DSA (۶۰ دقیقه) — Top K Frequent Elements

**مسئله:** آرایه و عدد `k`. `k` عنصر پرتکرار را برگردان.

**راه‌حل ۱ — Heap:**
```java
public int[] topKFrequent(int[] nums, int k) {
    var freq = new HashMap<Integer, Integer>();
    for (var n : nums) freq.merge(n, 1, Integer::sum);
    
    var heap = new PriorityQueue<Map.Entry<Integer, Integer>>(
        Comparator.comparingInt(Map.Entry::getValue)
    );
    for (var e : freq.entrySet()) {
        heap.offer(e);
        if (heap.size() > k) heap.poll();
    }
    
    var result = new int[k];
    for (var i = k - 1; i >= 0; i--) {
        result[i] = heap.poll().getKey();
    }
    return result;
}
```

**راه‌حل ۲ — Bucket Sort (بهینه‌تر):**
```java
public int[] topKFrequent(int[] nums, int k) {
    var freq = new HashMap<Integer, Integer>();
    for (var n : nums) freq.merge(n, 1, Integer::sum);
    
    var buckets = new List[nums.length + 1];
    for (var e : freq.entrySet()) {
        var f = e.getValue();
        if (buckets[f] == null) buckets[f] = new ArrayList<>();
        buckets[f].add(e.getKey());
    }
    
    var result = new int[k];
    var idx = 0;
    for (var i = buckets.length - 1; i >= 0 && idx < k; i--) {
        if (buckets[i] != null) {
            for (var n : buckets[i]) {
                result[idx++] = n;
                if (idx == k) return result;
            }
        }
    }
    return result;
}
```

- **پیچیدگی راه‌حل ۱:** زمان O(n log k)، فضا O(n)
- **پیچیدگی راه‌حل ۲:** زمان O(n)، فضا O(n)
- **الگو:** HashMap + Heap/Bucket

### ✍️ تمرین
یک `Map<String, List<Integer>>` بساز با `Map.of` و `List.of` و روی آن iterate کن.

---

## 📅 روز ۶: Optional

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Optional** یک container است که ممکن است مقدار داشته باشد یا نداشته باشد. برای جلوگیری از `NullPointerException` طراحی شده.

**ساخت:**
```java
var present = Optional.of("hello");
var empty = Optional.empty();
var nullable = Optional.ofNullable(maybeNull);
```

**استفاده:**
```java
optional.ifPresent(System.out::println);
optional.orElse("default");
optional.orElseGet(() -> computeDefault());
optional.orElseThrow(() -> new RuntimeException("missing"));
optional.map(String::length).orElse(0);
optional.filter(s -> s.length() > 3);
```

**زنجیره‌سازی:**
```java
var result = findUser(id)
    .map(User::getAddress)
    .map(Address::getCity)
    .orElse("Unknown");
```

**اشتباهات رایج:**
- ❌ `optional.get()` بدون `isPresent()`
- ❌ `Optional` به‌عنوان فیلد کلاس یا پارامتر متد
- ❌ `Optional<List<T>>` — به‌جایش `List<T>` خالی برگردان
- ✅ فقط به‌عنوان نوع بازگشتی متد

**نکته‌ی مصاحبه:** `Optional` یک value-based class است؛ نباید برای identity یا sync استفاده شود.

### 🧩 بخش DSA (۶۰ دقیقه) — Two Sum II (Sorted Array)

**مسئله:** آرایه‌ی **مرتب** و `target`. دو ایندکس (۱-based) را برگردان.

**راه‌حل — Two Pointers:**
```java
public int[] twoSum(int[] numbers, int target) {
    var left = 0;
    var right = numbers.length - 1;
    while (left < right) {
        var sum = numbers[left] + numbers[right];
        if (sum == target) {
            return new int[]{left + 1, right + 1};
        } else if (sum < target) {
            left++;
        } else {
            right--;
        }
    }
    return new int[]{};
}
```

- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** Two Pointers

**نکته:** چون آرایه مرتب است، Two Pointers از HashMap سریع‌تر و کم‌حافظه‌تر است.

### ✍️ تمرین
یک متد `Optional<User> findById(int id)` بنویس که اگر پیدا شد `Optional.of(user)` وگرنه `Optional.empty()` برگرداند.

---

## 📅 روز ۷: مرور + پروژه

### 🎯 کارهای امروز

1. **مرور Java 17**: Sealed, Pattern Matching, `List.of`, Optional
2. **بازنویسی DSA**: این ۳ مسئله را دوباره حل کن:
    - Longest Substring Without Repeating Characters
    - Group Anagrams
    - Top K Frequent Elements
3. **Mock Interview**: با تایمر ۴۵ دقیقه، `Longest Repeating Character Replacement` را حل کن.
4. **پروژه‌ی هفته: Expression Evaluator**

### 🎁 پروژه‌ی هفته: Expression Evaluator

یک ارزیاب expression ساده با Sealed + Record + Pattern Matching بساز:

```java
public sealed interface Expr permits Num, Add, Sub, Mul, Div, Neg {}

public record Num(double value) implements Expr {}
public record Add(Expr left, Expr right) implements Expr {}
public record Sub(Expr left, Expr right) implements Expr {}
public record Mul(Expr left, Expr right) implements Expr {}
public record Div(Expr left, Expr right) implements Expr {}
public record Neg(Expr operand) implements Expr {}

public class Evaluator {
    public static double eval(Expr e) {
        return switch (e) {
            case Num n -> n.value();
            case Add a -> eval(a.left()) + eval(a.right());
            case Sub s -> eval(s.left()) - eval(s.right());
            case Mul m -> eval(m.left()) * eval(m.right());
            case Div d -> eval(d.left()) / eval(d.right());
            case Neg n -> -eval(n.operand());
        };
    }
    
    public static void main(String[] args) {
        // (2 + 3) * 4
        Expr e = new Mul(
            new Add(new Num(2), new Num(3)),
            new Num(4)
        );
        System.out.println(eval(e)); // 20.0
    }
}
```

**توسعه‌ی اختیاری:**
- `simplify(Expr)` — ساده‌سازی
- `toString(Expr)` — چاپ به‌صورت infix
- `sealed interface Stmt` برای متغیرها

### 📝 چک‌لیست پایان هفته

- [ ] `sealed interface` ساخته‌ام
- [ ] `sealed` + `record` ترکیب کرده‌ام
- [ ] `switch` pattern نوشته‌ام
- [ ] `List.of`, `Map.of` استفاده کرده‌ام
- [ ] `Optional` را درست به‌کار برده‌ام
- [ ] ۷ مسئله‌ی DSA را حل کرده‌ام
- [ ] پروژه‌ی Expression Evaluator را کامل کرده‌ام
- [ ] Mock Interview انجام داده‌ام

---

## 📊 آمار پایان هفته ۲

اگر طبق برنامه پیش رفته باشی:

| مورد | تعداد |
|---|---|
| ویژگی‌های Java 17 یادگرفته | ۵ |
| مسائل DSA | ۷ |
| پروژه | ۱ |
| Mock Interview | ۱ |
| **مجموع مسائل تا الان** | **۱۴** |
| **مجموع ویژگی‌ها تا الان** | **۱۰** |

---

## 💡 نکات مهم برای هفته ۳

هفته‌ی بعد می‌رویم سراغ:
- **Stream API** (پایه‌ای برای کد مدرن)
- **Linked List / Stack / Queue**
- **بازنویسی کدهای Java 8 با Stream**

اگر خواستی، می‌توانم:
- **هفته‌ی سوم** را با همین سطح جزئیات بنویسم
- یک **پروژه‌ی Maven** آماده کنم که این کدها را در آن نگه داری
- یک **بانک سؤال Mock Interview** برای Java 17 بسازم

کدام را اول شروع کنیم؟

</div>



<!-- SOURCE: week3.md -->
# File: week3.md

# File: /pragraming/javaCore/java17/doc/week3.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


عالی! هفته‌ی سوم روی **Stream API** (قلب کد مدرن جاوا)، **Linked List**, **Stack**, و **Queue** تمرکز دارد. این هفته پلی است بین Java 8 که بلدی و Java 17 که می‌خواهی مسلط شوی.

---

## 📅 هفته ۳ — روز ۱: Stream API (مقدمه)

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Stream** یک pipeline از عملیات روی داده است. Stream خودش داده نگه نمی‌دارد؛ فقط روی منبع (Collection, Array, I/O) کار می‌کند.

**ساخت Stream:**
</div>


```java
var list = List.of(1, 2, 3, 4, 5);

var s1 = list.stream();                          // از Collection
var s2 = Arrays.stream(new int[]{1, 2, 3});     // از Array
var s3 = Stream.of(1, 2, 3);                     // مستقیم
var s4 = IntStream.range(1, 6);                  // 1..5
var s5 = IntStream.rangeClosed(1, 5);            // 1..5 شامل 5
var s6 = Stream.iterate(1, n -> n * 2).limit(5); // 1,2,4,8,16
var s7 = Stream.generate(Math::random).limit(3); // تصادفی
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**دو نوع عملیات:**
- **Intermediate** (تنبل): `map`, `filter`, `sorted`, `distinct`, `limit`, `skip`, `peek`, `flatMap`
- **Terminal** (اجراشونده): `collect`, `forEach`, `reduce`, `count`, `anyMatch`, `allMatch`, `findFirst`, `min`, `max`, `toArray`

**مثال پایه:**
</div>


```java
var result = list.stream()
    .filter(n -> n % 2 == 0)
    .map(n -> n * n)
    .sorted()
    .toList();  // Java 16+
// [4, 16]
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکات مهم:**
- Stream یک‌بار مصرف است. بعد از terminal operation، دیگر قابل استفاده نیست.
- عملیات‌ها تنبل‌اند: تا terminal نرسد، اجرا نمی‌شوند.
- Stream موازی (`parallelStream`) فقط وقتی مفید است که کار سنگین و داده زیاد باشد.

**نکته‌ی مصاحبه:** `map` یک‌به‌یک است، `flatMap` یک‌به‌چند. `Stream` vs `Collection`: Collection داده دارد، Stream pipeline است.

### 🧩 بخش DSA (۶۰ دقیقه) — Reverse Linked List

**مسئله:** یک singly linked list را معکوس کن.

**تعریف Node:**
</div>


```java
class ListNode {
    int val;
    ListNode next;
    ListNode(int val) { this.val = val; }
    ListNode(int val, ListNode next) { this.val = val; this.next = next; }
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**راه‌حل — Iterative:**
</div>


```java
public ListNode reverseList(ListNode head) {
    ListNode prev = null;
    var curr = head;
    while (curr != null) {
        var next = curr.next;
        curr.next = prev;
        prev = curr;
        curr = next;
    }
    return prev;
}
```

**راه‌حل — Recursive:**
```java
public ListNode reverseList(ListNode head) {
    if (head == null || head.next == null) return head;
    var newHead = reverseList(head.next);
    head.next.next = head;
    head.next = null;
    return newHead;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(1) iterative / O(n) recursive
- **الگو:** Pointer Manipulation

**نکته‌ی Java 17:** می‌توانی از `record` برای Node استفاده کنی اگر immutable باشد، ولی در این مسئله نیاز به تغییر `next` داریم، پس `class` بهتر است.

### ✍️ تمرین
یک `Stream<Integer>` از اعداد ۱ تا ۱۰۰ بساز، اعداد بخش‌پذیر بر ۳ را فیلتر کن، مربعشان را بگیر و جمع کن.

---

## 📅 روز ۲: Stream — `map`, `filter`, `flatMap`

### 🎓 بخش Java 17 (۳۰ دقیقه)

**`map`** — تبدیل هر عنصر:
```java
var names = List.of("ali", "sara", "reza");
var upper = names.stream()
    .map(String::toUpperCase)
    .toList();
// [ALI, SARA, REZA]
```

**`filter`** — انتخاب بر اساس شرط:
```java
var evens = IntStream.rangeClosed(1, 10)
    .filter(n -> n % 2 == 0)
    .boxed()
    .toList();
// [2, 4, 6, 8, 10]
```

**`flatMap`** — یک‌به‌چند:
```java
var words = List.of("hello world", "java 17");
var letters = words.stream()
    .flatMap(w -> Arrays.stream(w.split(" ")))
    .toList();
// [hello, world, java, 17]
```

**مثال ترکیبی — فایل و کلمات:**
```java
var wordCount = Files.lines(Path.of("file.txt"))
    .flatMap(line -> Arrays.stream(line.split("\\s+")))
    .map(String::toLowerCase)
    .filter(w -> !w.isBlank())
    .collect(Collectors.groupingBy(w -> w, Collectors.counting()));
```

**نکته‌ی مصاحبه:** `flatMap` برای "unwrapping" ساختارهای nested است. مثال: `List<List<T>>` → `List<T>`.

### 🧩 بخش DSA (۶۰ دقیقه) — Merge Two Sorted Lists

**مسئله:** دو لیست مرتب را در یک لیست مرتب ادغام کن.

```java
public ListNode mergeTwoLists(ListNode l1, ListNode l2) {
    var dummy = new ListNode(0);
    var tail = dummy;
    while (l1 != null && l2 != null) {
        if (l1.val <= l2.val) {
            tail.next = l1;
            l1 = l1.next;
        } else {
            tail.next = l2;
            l2 = l2.next;
        }
        tail = tail.next;
    }
    tail.next = (l1 != null) ? l1 : l2;
    return dummy.next;
}
```

- **پیچیدگی:** زمان O(n+m)، فضا O(1)
- **الگو:** Two Pointers + Dummy Node

**نکته:** Dummy Node یک trick کلاسیک است که کد را ساده می‌کند و edge caseها را حذف می‌کند.

### ✍️ تمرین
یک `List<List<Integer>>` بساز و با `flatMap` همه را در یک `List<Integer>` بریز، سپس `distinct` و `sorted` کن.

---

## 📅 روز ۳: Stream — `reduce`, `collect`, `groupingBy`

### 🎓 بخش Java 17 (۳۰ دقیقه)

**`reduce`** — تجمیع:
```java
var sum = IntStream.rangeClosed(1, 10).reduce(0, Integer::sum);
// 55

var product = IntStream.rangeClosed(1, 5).reduce(1, (a, b) -> a * b);
// 120

var max = list.stream().reduce(Integer::max);
```

**`collect`** — جمع‌آوری:
```java
var list = stream.collect(Collectors.toList());       // یا .toList()
var set = stream.collect(Collectors.toSet());
var map = stream.collect(Collectors.toMap(
    User::id, User::name
));
var joined = names.stream().collect(Collectors.joining(", "));
```

**`groupingBy`:**
```java
var byDept = employees.stream()
    .collect(Collectors.groupingBy(Employee::department));
// Map<String, List<Employee>>

var countByDept = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        Collectors.counting()
    ));
// Map<String, Long>

var avgSalaryByDept = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        Collectors.averagingDouble(Employee::salary)
    ));
```

**`partitioningBy`:**
```java
var partitioned = numbers.stream()
    .collect(Collectors.partitioningBy(n -> n > 0));
// Map<Boolean, List<Integer>>
```

**`teeing` (Java 12+):**
```java
var result = numbers.stream().collect(Collectors.teeing(
    Collectors.minBy(Integer::compareTo),
    Collectors.maxBy(Integer::compareTo),
    (min, max) -> "Min: " + min.orElseThrow() + ", Max: " + max.orElseThrow()
));
```

**نکته‌ی مصاحبه:** `groupingBy` + downstream collector یکی از پرکاربردترین ترکیب‌هاست. در مصاحبه‌های SQL-محور جاوا، این را از تو می‌پرسند.

### 🧩 بخش DSA (۶۰ دقیقه) — Linked List Cycle

**مسئله:** آیا لیست حلقه دارد؟

**راه‌حل — Floyd's Tortoise and Hare:**
```java
public boolean hasCycle(ListNode head) {
    var slow = head;
    var fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) return true;
    }
    return false;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** Fast & Slow Pointers

**نسخه‌ی پیشرفته — پیدا کردن شروع حلقه:**
```java
public ListNode detectCycle(ListNode head) {
    var slow = head;
    var fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) {
            var entry = head;
            while (entry != slow) {
                entry = entry.next;
                slow = slow.next;
            }
            return entry;
        }
    }
    return null;
}
```

### ✍️ تمرین
یک `List<Employee>` بساز و با `groupingBy` میانگین حقوق هر دپارتمان را حساب کن.

---

## 📅 روز ۴: Stack و Queue

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Stack با `ArrayDeque`:**
```java
var stack = new ArrayDeque<Integer>();
stack.push(1);
stack.push(2);
stack.push(3);
System.out.println(stack.pop());  // 3
System.out.println(stack.peek()); // 2
System.out.println(stack.isEmpty()); // false
```

**چرا `ArrayDeque` و نه `Stack`؟**
- `Stack` قدیمی است و از `Vector` ارث‌بری می‌کند (synchronized، کند).
- `ArrayDeque` سریع‌تر، بدون synchronization اضافی.
- `ArrayDeque` هم stack و هم queue است.

**Queue با `ArrayDeque`:**
```java
var queue = new ArrayDeque<Integer>();
queue.offer(1);
queue.offer(2);
queue.offer(3);
System.out.println(queue.poll());  // 1
System.out.println(queue.peek());  // 2
```

**تفاوت متدها:**
| عملیات | صف (Queue) | پشته (Stack) |
|---|---|---|
| افزودن | `offer` / `add` | `push` / `addFirst` |
| حذف | `poll` / `remove` | `pop` / `removeFirst` |
| دیدن | `peek` | `peek` / `peekFirst` |

**`PriorityQueue`:**
```java
var pq = new PriorityQueue<Integer>(); // min-heap
pq.offer(3); pq.offer(1); pq.offer(2);
System.out.println(pq.poll()); // 1

// max-heap
var maxPq = new PriorityQueue<Integer>(Comparator.reverseOrder());
```

**نکته‌ی مصاحبه:** `ArrayDeque` هرگز `null` را قبول نمی‌کند (چون `null` نشانه‌ی خالی بودن است). `PriorityQueue` بر اساس heap پیاده شده، نه sorted list؛ پس iterate روی آن ترتیب ندارد.

### 🧩 بخش DSA (۶۰ دقیقه) — Valid Parentheses

**مسئله:** رشته‌ای از `()[]{}` داده شده. آیا معتبر است؟

```java
public boolean isValid(String s) {
    var stack = new ArrayDeque<Character>();
    for (var c : s.toCharArray()) {
        switch (c) {
            case '(', '[', '{' -> stack.push(c);
            case ')' -> { if (stack.isEmpty() || stack.pop() != '(') return false; }
            case ']' -> { if (stack.isEmpty() || stack.pop() != '[') return false; }
            case '}' -> { if (stack.isEmpty() || stack.pop() != '{') return false; }
        }
    }
    return stack.isEmpty();
}
```

**نکته‌ی Java 17:** از `switch` expression با `->` استفاده کردم که خوانا‌تر از `case ... break` است.

- **پیچیدگی:** زمان O(n)، فضا O(n)
- **الگو:** Stack

### ✍️ تمرین
یک `MyStack<T>` با `ArrayDeque` بنویس و متدهای `push`, `pop`, `peek`, `isEmpty` را پیاده کن.

---

## 📅 روز ۵: Stack — مسائل کلاسیک

### 🎓 بخش Java 17 (۳۰ دقیقه)

**الگوهای رایج Stack:**
- **Monotonic Stack** — برای پیدا کردن next greater/smaller element
- **Expression Evaluation** — infix/postfix
- **Backtracking iterative**
- **Balanced parentheses**

**Monotonic Stack مثال:**
```java
// Next Greater Element
public int[] nextGreater(int[] nums) {
    var n = nums.length;
    var result = new int[n];
    Arrays.fill(result, -1);
    var stack = new ArrayDeque<Integer>(); // ایندکس‌ها
    for (var i = 0; i < n; i++) {
        while (!stack.isEmpty() && nums[stack.peek()] < nums[i]) {
            result[stack.pop()] = nums[i];
        }
        stack.push(i);
    }
    return result;
}
```

**نکته:** Monotonic Stack یک تکنیک O(n) برای مسائلی است که به‌نظر O(n²) می‌رسند.

### 🧩 بخش DSA (۶۰ دقیقه) — Min Stack

**مسئله:** یک Stack طراحی کن که `push`, `pop`, `top`, `getMin` را در O(1) انجام دهد.

```java
class MinStack {
    private final ArrayDeque<Integer> stack = new ArrayDeque<>();
    private final ArrayDeque<Integer> minStack = new ArrayDeque<>();
    
    public void push(int val) {
        stack.push(val);
        if (minStack.isEmpty() || val <= minStack.peek()) {
            minStack.push(val);
        }
    }
    
    public void pop() {
        var val = stack.pop();
        if (val.equals(minStack.peek())) {
            minStack.pop();
        }
    }
    
    public int top() {
        return stack.peek();
    }
    
    public int getMin() {
        return minStack.peek();
    }
}
```

- **پیچیدگی:** همه‌ی عملیات‌ها O(1)
- **الگو:** Auxiliary Stack

**نکته:** استفاده از `equals` به‌جای `==` برای مقایسه‌ی `Integer` مهم است (چون `==` فقط برای مقادیر -128..127 درست است).

### ✍️ تمرین
با `nextGreater`، مسائل Next Smaller Element و Daily Temperatures را هم حل کن.

---

## 📅 روز ۶: Queue و Deque — مسائل

### 🎓 بخش Java 17 (۳۰ دقیقه)

**الگوهای رایج Queue:**
- **BFS** در گراف/درخت
- **Sliding Window Maximum** با Deque
- **Task Scheduling** با PriorityQueue
- **Producer-Consumer** با `BlockingQueue`

**Sliding Window Maximum — Monotonic Deque:**
```java
public int[] maxSlidingWindow(int[] nums, int k) {
    var deque = new ArrayDeque<Integer>(); // ایندکس‌ها، کاهشی
    var result = new int[nums.length - k + 1];
    var idx = 0;
    for (var i = 0; i < nums.length; i++) {
        // حذف از جلو اگر بیرون پنجره است
        while (!deque.isEmpty() && deque.peekFirst() <= i - k) {
            deque.pollFirst();
        }
        // حذف از عقب اگر کوچک‌تر از فعلی است
        while (!deque.isEmpty() && nums[deque.peekLast()] < nums[i]) {
            deque.pollLast();
        }
        deque.offerLast(i);
        // اضافه به نتیجه
        if (i >= k - 1) {
            result[idx++] = nums[deque.peekFirst()];
        }
    }
    return result;
}
```

**نکته‌ی مصاحبه:** این مسئله یکی از سخت‌ترین مسائل Queue است. اگر بتوانی با Monotonic Deque توضیح بدهی، امتیاز بزرگی می‌گیری.

### 🧩 بخش DSA (۶۰ دقیقه) — Implement Queue using Stacks

**مسئله:** یک Queue با دو Stack پیاده کن.

```java
class MyQueue {
    private final ArrayDeque<Integer> inStack = new ArrayDeque<>();
    private final ArrayDeque<Integer> outStack = new ArrayDeque<>();
    
    public void push(int x) {
        inStack.push(x);
    }
    
    public int pop() {
        if (outStack.isEmpty()) {
            while (!inStack.isEmpty()) {
                outStack.push(inStack.pop());
            }
        }
        return outStack.pop();
    }
    
    public int peek() {
        if (outStack.isEmpty()) {
            while (!inStack.isEmpty()) {
                outStack.push(inStack.pop());
            }
        }
        return outStack.peek();
    }
    
    public boolean empty() {
        return inStack.isEmpty() && outStack.isEmpty();
    }
}
```

- **پیچیدگی:** amortized O(1) برای هر عملیات
- **الگو:** Two Stacks

### ✍️ تمرین
یک `BlockingQueue` ساده با `ArrayDeque` و `synchronized` پیاده کن.

---

## 📅 روز ۷: مرور + پروژه

### 🎯 کارهای امروز

1. **مرور Stream API**: `map`, `filter`, `flatMap`, `reduce`, `collect`, `groupingBy`
2. **مرور Stack/Queue**: `ArrayDeque`, `PriorityQueue`, Monotonic Stack
3. **بازنویسی DSA**:
    - Reverse Linked List (هم iterative هم recursive)
    - Valid Parentheses (با `switch` expression)
    - Min Stack
4. **Mock Interview**: با تایمر ۴۵ دقیقه، `Sliding Window Maximum` را حل کن.
5. **پروژه‌ی هفته: Employee Analytics با Stream**

### 🎁 پروژه‌ی هفته: Employee Analytics

یک برنامه بنویس که یک `List<Employee>` می‌گیرد و با Stream این گزارش‌ها را می‌سازد:

```java
public record Employee(String name, String department, double salary, int age) {}

public class EmployeeAnalytics {
    
    // میانگین حقوق هر دپارتمان
    public static Map<String, Double> avgSalaryByDept(List<Employee> employees) {
        return employees.stream()
            .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.averagingDouble(Employee::salary)
            ));
    }
    
    // گران‌ترین کارمند هر دپارتمان
    public static Map<String, Optional<Employee>> topPaidByDept(List<Employee> employees) {
        return employees.stream()
            .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.maxBy(Comparator.comparingDouble(Employee::salary))
            ));
    }
    
    // اسامی مرتب‌شده‌ی کارمندان با حقوق بالای میانگین
    public static List<String> highEarners(List<Employee> employees) {
        var avg = employees.stream()
            .mapToDouble(Employee::salary)
            .average()
            .orElse(0);
        return employees.stream()
            .filter(e -> e.salary() > avg)
            .map(Employee::name)
            .sorted()
            .toList();
    }
    
    // تعداد کارمندان هر دپارتمان
    public static Map<String, Long> countByDept(List<Employee> employees) {
        return employees.stream()
            .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.counting()
            ));
    }
    
    // بخش‌بندی بر اساس سن
    public static Map<Boolean, List<Employee>> partitionByAge(
            List<Employee> employees, int threshold) {
        return employees.stream()
            .collect(Collectors.partitioningBy(e -> e.age() >= threshold));
    }
}
```

**توسعه‌ی اختیاری:**
- `Map<String, DoubleSummaryStatistics>` با `Collectors.summarizingDouble`
- گزارش با `Collectors.joining` برای چاپ
- `teeing` برای min و max همزمان

### 📝 چک‌لیست پایان هفته

- [ ] `Stream` را در ۵ جای مختلف استفاده کرده‌ام
- [ ] `flatMap` را در یک مسئله‌ی واقعی به‌کار برده‌ام
- [ ] `groupingBy` + downstream collector نوشته‌ام
- [ ] `ArrayDeque` را برای Stack و Queue استفاده کرده‌ام
- [ ] `PriorityQueue` با Comparator سفارشی نوشته‌ام
- [ ] `Monotonic Stack` را پیاده کرده‌ام
- [ ] ۷ مسئله‌ی DSA را حل کرده‌ام
- [ ] پروژه‌ی Employee Analytics را کامل کرده‌ام
- [ ] Mock Interview انجام داده‌ام

---

## 📊 آمار پایان هفته ۳

| مورد | تعداد |
|---|---|
| ویژگی‌های Java 17/Stream | ۶ |
| مسائل DSA | ۷ |
| پروژه | ۱ |
| Mock Interview | ۱ |
| **مجموع مسائل تا الان** | **۲۱** |
| **مجموع ویژگی‌ها تا الان** | **۱۶** |

---

## 💡 نکات مهم برای هفته ۴

هفته‌ی بعد می‌رویم سراغ:
- **Stream پیشرفته**: `IntStream`, `parallelStream`, `Collectors.teeing`
- **Binary Search**: پیاده‌سازی و مسائل
- **Sorting**: Merge, Quick, Heap
- **Comparator پیشرفته**: `thenComparing`, `reversed`, `nullsFirst`

اگر خواستی، می‌توانم:
- **هفته‌ی چهارم** را با همین سطح جزئیات بنویسم
- یک **پروژه‌ی Maven کامل** با تمام کدهای سه هفته بسازم
- یک **بانک ۵۰ سؤال Mock Interview** درباره Java 17 + DSA بسازم

کدام را اول شروع کنیم؟

</div>



<!-- SOURCE: week4.md -->
# File: week4.md

# File: /pragraming/javaCore/java17/doc/week4.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


عالی! هفته‌ی چهارم روی **Stream پیشرفته**، **Binary Search**، **الگوریتم‌های مرتب‌سازی**، و **Comparator پیشرفته** تمرکز دارد. این هفته پایه‌ی مصاحبه‌های فنی جدی است.

---

## 📅 هفته ۴ — روز ۱: IntStream و Streamهای تخصصی

### 🎓 بخش Java 17 (۳۰ دقیقه)

**چرا IntStream؟** برای جلوگیری از autoboxing. `Stream<Integer>` هر عنصر را box می‌کند؛ `IntStream` مستقیم روی `int` کار می‌کند.

**ساخت:**
</div>


```java
var range = IntStream.range(1, 5);        // 1,2,3,4
var closed = IntStream.rangeClosed(1, 5); // 1,2,3,4,5
var fromArray = Arrays.stream(new int[]{1, 2, 3});
var chars = "hello".chars();              // IntStream از کاراکترها
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**متدهای اختصاصی:**
</div>


```java
IntStream.rangeClosed(1, 10)
    .filter(n -> n % 2 == 0)
    .map(n -> n * n)          // int → int (بدون boxing)
    .sum();                    // 220

var stats = IntStream.of(3, 1, 4, 1, 5, 9).summaryStatistics();
stats.getMin();    // 1
stats.getMax();    // 9
stats.getSum();    // 23
stats.getAverage(); // 3.833...
stats.getCount();  // 6
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**تبدیل بین Stream و IntStream:**
</div>


```java
var boxed = IntStream.range(1, 5).boxed();        // IntStream → Stream<Integer>
var unboxed = list.stream().mapToInt(Integer::intValue); // Stream<Integer> → IntStream
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**متدهای مفید دیگر:**
</div>


```java
IntStream.rangeClosed(1, 5)
    .mapToObj(i -> "Item " + i)   // IntStream → Stream<String>
    .forEach(System.out::println);

"hello world".chars()
    .filter(Character::isLetter)
    .mapToObj(c -> (char) c)
    .forEach(System.out::print); // helloworld
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکته‌ی مصاحبه:** `IntStream`, `LongStream`, `DoubleStream` برای کارایی هستند. `mapToInt`, `mapToLong`, `mapToDouble` برای تبدیل از Stream معمولی استفاده می‌شوند.

### 🧩 بخش DSA (۶۰ دقیقه) — Binary Search (پیاده‌سازی)

**مسئله:** جستجوی دودویی در آرایه‌ی مرتب.

**راه‌حل iterative (استاندارد):**
</div>


```java
public int binarySearch(int[] nums, int target) {
    var left = 0;
    var right = nums.length - 1;
    while (left <= right) {
        var mid = left + (right - left) / 2;  // جلوگیری از overflow
        if (nums[mid] == target) return mid;
        if (nums[mid] < target) left = mid + 1;
        else right = mid - 1;
    }
    return -1;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**راه‌حل recursive:**
</div>


```java
public int binarySearch(int[] nums, int target) {
    return search(nums, target, 0, nums.length - 1);
}

private int search(int[] nums, int target, int left, int right) {
    if (left > right) return -1;
    var mid = left + (right - left) / 2;
    if (nums[mid] == target) return mid;
    if (nums[mid] < target) return search(nums, target, mid + 1, right);
    return search(nums, target, left, mid - 1);
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکات حیاتی:**
- `left + (right - left) / 2` بهتر از `(left + right) / 2` است (overflow).
- `while (left <= right)` — دقت کن که `<=` است نه `<`.
- پیچیدگی: زمان O(log n)، فضا O(1).

**الگوی `lower_bound` و `upper_bound`:**
</div>


```java
// اولین ایندکسی که nums[i] >= target
int lowerBound(int[] nums, int target) {
    var left = 0;
    var right = nums.length;
    while (left < right) {
        var mid = left + (right - left) / 2;
        if (nums[mid] < target) left = mid + 1;
        else right = mid;
    }
    return left;
}

// اولین ایندکسی که nums[i] > target
int upperBound(int[] nums, int target) {
    var left = 0;
    var right = nums.length;
    while (left < right) {
        var mid = left + (right - left) / 2;
        if (nums[mid] <= target) left = mid + 1;
        else right = mid;
    }
    return left;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">




**نکته‌ی مصاحبه:** در مصاحبه‌ها از تو می‌خواهند Binary Search را برای "پیدا کردن مرز" بنویسی، نه فقط پیدا کردن یک عدد. `lowerBound` و `upperBound` را حفظ کن.

### ✍️ تمرین
یک متد `int countOccurrences(int[] nums, int target)` بنویس که با `lowerBound` و `upperBound` تعداد تکرار را در O(log n) حساب کند.

---

## 📅 روز ۲: Binary Search روی جواب

### 🎓 بخش Java 17 (۳۰ دقیقه)

**الگوی "Binary Search on Answer":** وقتی جواب یک عدد در بازه‌ی مشخصی است و می‌توانی چک کنی که یک جواب خاص معتبر است یا نه.

**ساختار کلی:**
</div>


```java
int binarySearchOnAnswer(int low, int high) {
    while (low < high) {
        var mid = low + (high - low) / 2;
        if (isValid(mid)) high = mid;
        else low = mid + 1;
    }
    return low;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**مثال: Koko Eating Bananas (LeetCode 875)**
</div>


```java
public int minEatingSpeed(int[] piles, int h) {
    var low = 1;
    var high = Arrays.stream(piles).max().orElse(1);
    while (low < high) {
        var mid = low + (high - low) / 2;
        if (canFinish(piles, h, mid)) high = mid;
        else low = mid + 1;
    }
    return low;
}

private boolean canFinish(int[] piles, int h, int speed) {
    var hours = 0;
    for (var p : piles) {
        hours += (p + speed - 1) / speed;  // ceil division
    }
    return hours <= h;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکته‌ی Java 17:** از `Arrays.stream(piles).max()` استفاده کردم که idiomatic است. `(p + speed - 1) / speed` یک trick برای ceil division.

### 🧩 بخش DSA (۶۰ دقیقه) — Search in Rotated Sorted Array

**مسئله:** آرایه‌ی مرتبی که در نقطه‌ای چرخیده. `target` را پیدا کن.

</div>


```java
public int search(int[] nums, int target) {
    var left = 0;
    var right = nums.length - 1;
    while (left <= right) {
        var mid = left + (right - left) / 2;
        if (nums[mid] == target) return mid;
        
        // کدام نیمه مرتب است؟
        if (nums[left] <= nums[mid]) {
            // نیمه‌ی چپ مرتب
            if (nums[left] <= target && target < nums[mid]) right = mid - 1;
            else left = mid + 1;
        } else {
            // نیمه‌ی راست مرتب
            if (nums[mid] < target && target <= nums[right]) left = mid + 1;
            else right = mid - 1;
        }
    }
    return -1;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


- **پیچیدگی:** زمان O(log n)، فضا O(1)
- **الگو:** Modified Binary Search

**نکته:** این مسئله سخت است چون باید تشخیص بدهی کدام نیمه مرتب است. شرط `nums[left] <= nums[mid]` کلید است.

### ✍️ تمرین
مسئله‌ی Find Minimum in Rotated Sorted Array را با همان منطق حل کن.

---

## 📅 روز ۳: Merge Sort

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Merge Sort** یک الگوریتم divide-and-conquer با پیچیدگی O(n log n) است.
</div>


```java
public void mergeSort(int[] nums) {
    if (nums.length < 2) return;
    mergeSort(nums, 0, nums.length - 1);
}

private void mergeSort(int[] nums, int left, int right) {
    if (left >= right) return;
    var mid = left + (right - left) / 2;
    mergeSort(nums, left, mid);
    mergeSort(nums, mid + 1, right);
    merge(nums, left, mid, right);
}

private void merge(int[] nums, int left, int mid, int right) {
    var temp = new int[right - left + 1];
    var i = left;
    var j = mid + 1;
    var k = 0;
    
    while (i <= mid && j <= right) {
        if (nums[i] <= nums[j]) temp[k++] = nums[i++];
        else temp[k++] = nums[j++];
    }
    while (i <= mid) temp[k++] = nums[i++];
    while (j <= right) temp[k++] = nums[j++];
    
    System.arraycopy(temp, 0, nums, left, temp.length);
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نسخه‌ی Java 17 idiom — با `Arrays.copyOfRange`:**
</div>


```java
public int[] mergeSort(int[] nums) {
    if (nums.length < 2) return nums;
    var mid = nums.length / 2;
    var left = mergeSort(Arrays.copyOfRange(nums, 0, mid));
    var right = mergeSort(Arrays.copyOfRange(nums, mid, nums.length));
    return merge(left, right);
}

private int[] merge(int[] a, int[] b) {
    var result = new int[a.length + b.length];
    var i = 0; var j = 0; var k = 0;
    while (i < a.length && j < b.length) {
        result[k++] = (a[i] <= b[j]) ? a[i++] : b[j++];
    }
    while (i < a.length) result[k++] = a[i++];
    while (j < b.length) result[k++] = b[j++];
    return result;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">



**ویژگی‌ها:**
- **Stable**: ترتیب عناصر مساوی حفظ می‌شود
- **پیچیدگی:** زمان O(n log n) در همه‌ی حالات، فضا O(n)
- **کاربرد**: مرتب‌سازی linked list، external sorting، inversion count

**نکته‌ی مصاحبه:** Merge Sort بهترین گزینه برای linked list است چون نیازی به random access ندارد.

### 🧩 بخش DSA (۶۰ دقیقه) — Sort Colors (Dutch National Flag)

**مسئله:** آرایه‌ای از ۰، ۱، ۲. in-place مرتب کن.

**راه‌حل — Three Pointers:**
</div>


```java
public void sortColors(int[] nums) {
    var low = 0;
    var mid = 0;
    var high = nums.length - 1;
    while (mid <= high) {
        switch (nums[mid]) {
            case 0 -> { swap(nums, low++, mid++); }
            case 1 -> { mid++; }
            case 2 -> { swap(nums, mid, high--); }
        }
    }
}

private void swap(int[] nums, int i, int j) {
    var t = nums[i];
    nums[i] = nums[j];
    nums[j] = t;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** Dutch National Flag

**نکته‌ی Java 17:** از `switch` expression استفاده کردم که خوانا‌تر است. دقت کن `mid` وقتی با ۰ swap می‌شود باید `mid++` شود، ولی با ۲ نه.

### ✍️ تمرین
الگوریتم Merge Sort را طوری تغییر بده که تعداد inversionها را هم بشمارد (Inversion Count).

---

## 📅 روز ۴: Quick Sort

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Quick Sort** با pivot و partition کار می‌کند.
</div>


```java
public void quickSort(int[] nums) {
    quickSort(nums, 0, nums.length - 1);
}

private void quickSort(int[] nums, int low, int high) {
    if (low < high) {
        var pivot = partition(nums, low, high);
        quickSort(nums, low, pivot - 1);
        quickSort(nums, pivot + 1, high);
    }
}

private int partition(int[] nums, int low, int high) {
    var pivot = nums[high];
    var i = low - 1;
    for (var j = low; j < high; j++) {
        if (nums[j] <= pivot) {
            i++;
            swap(nums, i, j);
        }
    }
    swap(nums, i + 1, high);
    return i + 1;
}

private void swap(int[] nums, int i, int j) {
    var t = nums[i];
    nums[i] = nums[j];
    nums[j] = t;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**بهبود: Random Pivot**
</div>


```java
private int partition(int[] nums, int low, int high) {
    var randomIdx = low + new Random().nextInt(high - low + 1);
    swap(nums, randomIdx, high);
    // ... ادامه مثل قبل
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**ویژگی‌ها:**
- **پیچیدگی:** میانگین O(n log n)، بدترین O(n²) (با pivot بد)
- **فضا:** O(log n) برای recursion stack
- **Stable:** ❌ (نسخه‌ی استاندارد ناپایدار است)
- **در عمل سریع‌تر از Merge Sort** برای آرایه‌ها

**مقایسه‌ی Merge vs Quick:**

| ویژگی | Merge Sort | Quick Sort |
|---|---|---|
| زمان (میانگین) | O(n log n) | O(n log n) |
| زمان (بدترین) | O(n log n) | O(n²) |
| فضا | O(n) | O(log n) |
| Stable | ✅ | ❌ |
| کاربرد | Linked List, External | Array, in-place |

**نکته‌ی مصاحبه:** `Arrays.sort()` در جاوا برای primitiveها از Dual-Pivot Quicksort و برای objectها از Timsort (ترکیب Merge + Insertion) استفاده می‌کند. این سؤال خیلی رایج است.

### 🧩 بخش DSA (۶۰ دقیقه) — Kth Largest Element

**مسئله:** k-امین بزرگ‌ترین عنصر را پیدا کن.

**راه‌حل ۱ — Quick Select (میانگین O(n)):**
</div>


```java
public int findKthLargest(int[] nums, int k) {
    var target = nums.length - k; // ایندکس در آرایه‌ی مرتب
    return quickSelect(nums, 0, nums.length - 1, target);
}

private int quickSelect(int[] nums, int low, int high, int target) {
    var pivot = partition(nums, low, high);
    if (pivot == target) return nums[pivot];
    if (pivot < target) return quickSelect(nums, pivot + 1, high, target);
    return quickSelect(nums, low, pivot - 1, target);
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**راه‌حل ۲ — Min-Heap:**
</div>


```java
public int findKthLargest(int[] nums, int k) {
    var heap = new PriorityQueue<Integer>();
    for (var n : nums) {
        heap.offer(n);
        if (heap.size() > k) heap.poll();
    }
    return heap.peek();
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


- **Quick Select:** زمان میانگین O(n)، بدترین O(n²)، فضا O(1)
- **Heap:** زمان O(n log k)، فضا O(k)
- **الگو:** Quick Select / Heap

**نکته:** در مصاحبه، هر دو را بلد باش. Quick Select سریع‌تر است ولی Heap پایدارتر.

### ✍️ تمرین
یک `quickSort` با random pivot بنویس و با `Arrays.sort` مقایسه کن.

---

## 📅 روز ۵: Heap Sort و Comparator پیشرفته

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Heap Sort:**
</div>


```java
public void heapSort(int[] nums) {
    var n = nums.length;
    // ساخت max-heap
    for (var i = n / 2 - 1; i >= 0; i--) heapify(nums, n, i);
    // استخراج یک‌به‌یک
    for (var i = n - 1; i > 0; i--) {
        swap(nums, 0, i);
        heapify(nums, i, 0);
    }
}

private void heapify(int[] nums, int n, int i) {
    var largest = i;
    var left = 2 * i + 1;
    var right = 2 * i + 2;
    if (left < n && nums[left] > nums[largest]) largest = left;
    if (right < n && nums[right] > nums[largest]) largest = right;
    if (largest != i) {
        swap(nums, i, largest);
        heapify(nums, n, largest);
    }
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


- **پیچیدگی:** زمان O(n log n) در همه حالات، فضا O(1)
- **Stable:** ❌

**Comparator پیشرفته:**
</div>


```java
var employees = new ArrayList<Employee>();

// زنجیره‌سازی
employees.sort(
    Comparator.comparing(Employee::department)
        .thenComparing(Employee::name)
        .thenComparingDouble(Employee::salary).reversed()
);

// null handling
employees.sort(Comparator.nullsFirst(
    Comparator.comparing(Employee::name)
));

// معکوس
var bySalaryDesc = Comparator.comparingDouble(Employee::salary).reversed();

// طبیعی
employees.sort(Comparator.naturalOrder());

// سفارشی
employees.sort((a, b) -> Double.compare(b.salary(), a.salary()));
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکته‌ی Java 17 idiom:**
</div>


```java
// max با Comparator
var top = employees.stream()
    .max(Comparator.comparingDouble(Employee::salary))
    .orElseThrow();

// sort در Stream
var sorted = employees.stream()
    .sorted(Comparator.comparing(Employee::name))
    .toList();
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکته‌ی مصاحبه:** `Comparator.comparing(...).thenComparing(...)` بهترین روش برای مرتب‌سازی چندسطحی است. `reversed()` را در جای درست بگذار (بعد از `thenComparing` یا قبل از آن).

### 🧩 بخش DSA (۶۰ دقیقه) — Merge Intervals

**مسئله:** لیستی از بازه‌ها. بازه‌های همپوشان را ادغام کن.
</div>


```java
public int[][] merge(int[][] intervals) {
    if (intervals.length <= 1) return intervals;
    
    // مرتب‌سازی بر اساس شروع
    Arrays.sort(intervals, Comparator.comparingInt(a -> a[0]));
    
    var result = new ArrayList<int[]>();
    var current = intervals[0];
    result.add(current);
    
    for (var i = 1; i < intervals.length; i++) {
        var next = intervals[i];
        if (next[0] <= current[1]) {
            // همپوشان — ادغام
            current[1] = Math.max(current[1], next[1]);
        } else {
            current = next;
            result.add(current);
        }
    }
    return result.toArray(new int[0][]);
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


- **پیچیدگی:** زمان O(n log n) (مرتب‌سازی)، فضا O(n)
- **الگو:** Sort + Merge

**نکته‌ی Java 17:** `Comparator.comparingInt(a -> a[0])` idiomatic است. `result.toArray(new int[0][])` یک trick برای تبدیل List به Array است.

### ✍️ تمرین
مسئله‌ی `Insert Interval` را با همین منطق حل کن.

---

## 📅 روز ۶: Collectors.teeing و Stream پیشرفته

### 🎓 بخش Java 17 (۳۰ دقیقه)

**`Collectors.teeing` (Java 12+):** دو collector را همزمان اجرا می‌کند و نتایج را ترکیب می‌کند.
</div>


```java
// min و max همزمان
record MinMax(int min, int max) {}

var result = IntStream.of(3, 1, 4, 1, 5, 9).boxed()
    .collect(Collectors.teeing(
        Collectors.minBy(Integer::compareTo),
        Collectors.maxBy(Integer::compareTo),
        (min, max) -> new MinMax(min.orElseThrow(), max.orElseThrow())
    ));
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**مثال پیشرفته: گزارش employee**
</div>


```java
record DeptStats(long count, double avgSalary, double totalSalary) {}

var stats = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        Collectors.teeing(
            Collectors.counting(),
            Collectors.averagingDouble(Employee::salary),
            (count, avg) -> new DeptStats(count, avg, count * avg)
        )
    ));
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**`Collectors.summarizingDouble`:**
</div>


```java
var summary = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        Collectors.summarizingDouble(Employee::salary)
    ));
// Map<String, DoubleSummaryStatistics>
```

**`parallelStream`:**
```java
var sum = IntStream.rangeClosed(1, 1_000_000)
    .parallel()
    .sum();
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکته:** `parallelStream` فقط برای کارهای CPU-intensive و داده‌ی زیاد مفید است. برای I/O یا داده کم، overhead بیشتر از سود است.

**نکته‌ی مصاحبه:** `teeing` یک collector قدرتمند است که در مصاحبه‌های Java 17 خیلی دیده می‌شود. اگر بتوانی از آن استفاده کنی، نشان می‌دهی به‌روز هستی.

### 🧩 بخش DSA (۶۰ دقیقه) — Longest Increasing Subsequence (LIS)

**مسئله:** طولانی‌ترین زیردنباله‌ی صعودی را پیدا کن.

**راه‌حل ۱ — DP (O(n²)):**
</div>


```java
public int lengthOfLIS(int[] nums) {
    var n = nums.length;
    var dp = new int[n];
    Arrays.fill(dp, 1);
    var max = 1;
    for (var i = 1; i < n; i++) {
        for (var j = 0; j < i; j++) {
            if (nums[j] < nums[i]) {
                dp[i] = Math.max(dp[i], dp[j] + 1);
            }
        }
        max = Math.max(max, dp[i]);
    }
    return max;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**راه‌حل ۲ — Binary Search (O(n log n)):**
</div>


```java
public int lengthOfLIS(int[] nums) {
    var tails = new ArrayList<Integer>();
    for (var n : nums) {
        var idx = lowerBound(tails, n);
        if (idx == tails.size()) tails.add(n);
        else tails.set(idx, n);
    }
    return tails.size();
}

private int lowerBound(List<Integer> list, int target) {
    var left = 0;
    var right = list.size();
    while (left < right) {
        var mid = left + (right - left) / 2;
        if (list.get(mid) < target) left = mid + 1;
        else right = mid;
    }
    return left;
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">



- **راه‌حل ۱:** زمان O(n²)، فضا O(n)
- **راه‌حل ۲:** زمان O(n log n)، فضا O(n)
- **الگو:** DP + Binary Search

**نکته:** `tails` یک آرایه‌ی کمکی است که کوچک‌ترین tail ممکن برای هر طول را نگه می‌دارد. این trick مهم است.

### ✍️ تمرین
مسئله‌ی `Russian Doll Envelopes` را با LIS حل کن.

---

## 📅 روز ۷: مرور + پروژه

### 🎯 کارهای امروز

1. **مرور Stream پیشرفته**: `IntStream`, `teeing`, `summarizingDouble`, `parallelStream`
2. **مرور Binary Search**: standard, lowerBound, upperBound, on answer
3. **مرور Sorting**: Merge, Quick, Heap
4. **مرور Comparator**: `thenComparing`, `reversed`, `nullsFirst`
5. **بازنویسی DSA**:
    - Search in Rotated Sorted Array
    - Kth Largest Element (هر دو رویکرد)
    - Merge Intervals
6. **Mock Interview**: با تایمر ۴۵ دقیقه، `LIS` را حل کن.
7. **پروژه‌ی هفته: Sorting Visualizer CLI**

### 🎁 پروژه‌ی هفته: Sorting Visualizer CLI

یک برنامه بنویس که یک آرایه می‌گیرد و مراحل مرتب‌سازی را چاپ می‌کند.
</div>


```java
public class SortingVisualizer {
    
    public static void bubbleSort(int[] arr, Consumer<int[]> onStep) {
        var n = arr.length;
        for (var i = 0; i < n - 1; i++) {
            for (var j = 0; j < n - i - 1; j++) {
                if (arr[j] > arr[j + 1]) {
                    var t = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = t;
                    onStep.accept(arr);
                }
            }
        }
    }
    
    public static void printBar(int[] arr) {
        var max = Arrays.stream(arr).max().orElse(1);
        for (var v : arr) {
            var bar = "█".repeat(Math.max(1, v * 20 / max));
            System.out.printf("%3d %s%n", v, bar);
        }
        System.out.println("-".repeat(30));
    }
    
    public static void main(String[] args) {
        var arr = new int[]{5, 2, 8, 1, 9, 3};
        System.out.println("Before:");
        printBar(arr);
        
        bubbleSort(arr, SortingVisualizer::printBar);
        
        System.out.println("After:");
        printBar(arr);
    }
}
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">



**توسعه‌ی اختیاری:**
- Merge Sort, Quick Sort, Heap Sort را اضافه کن
- زمان هر الگوریتم را با `System.nanoTime()` اندازه بگیر
- با `Thread.sleep` انیمیشن واقعی بساز
- تعداد comparison و swap را بشمار

### 📝 چک‌لیست پایان هفته

- [ ] `IntStream` را در ۳ جای مختلف استفاده کرده‌ام
- [ ] `Collectors.teeing` نوشته‌ام
- [ ] `parallelStream` را تست کرده‌ام
- [ ] Binary Search را از حفظ نوشته‌ام
- [ ] `lowerBound` / `upperBound` را پیاده کرده‌ام
- [ ] Merge Sort, Quick Sort, Heap Sort را نوشته‌ام
- [ ] `Comparator.thenComparing` را در یک مسئله‌ی واقعی به‌کار برده‌ام
- [ ] ۷ مسئله‌ی DSA را حل کرده‌ام
- [ ] پروژه‌ی Sorting Visualizer را کامل کرده‌ام
- [ ] Mock Interview انجام داده‌ام

---

## 📊 آمار پایان هفته ۴

| مورد | تعداد |
|---|---|
| ویژگی‌های Java 17 | ۴ |
| الگوریتم‌های مرتب‌سازی | ۳ |
| مسائل DSA | ۷ |
| پروژه | ۱ |
| Mock Interview | ۱ |
| **مجموع مسائل تا الان** | **۲۸** |
| **مجموع ویژگی‌ها تا الان** | **۲۰** |

---

## 💡 نکات مهم برای هفته ۵

هفته‌ی بعد می‌رویم سراغ:
- **Pattern Matching for `switch`** (نسخه‌ی کامل، با preview در 17)
- **درخت‌ها**: Binary Tree, BST, پیمایش‌ها
- **Heap و PriorityQueue** در عمق
- **Trie** (مقدمه)

اگر خواستی، می‌توانم:
- **هفته‌ی پنجم** را با همین سطح جزئیات بنویسم
- یک **پروژه‌ی Maven کامل** با تمام کدهای چهار هفته بسازم
- یک **آزمون خودارزیابی** برای مرور چهار هفته‌ی گذشته طراحی کنم

کدام را اول شروع کنیم؟

</div>



<!-- SOURCE: week5.md -->
# File: week5.md

# File: /pragraming/javaCore/java17/doc/week5.md

عالی! هفته‌ی پنجم روی **Pattern Matching for `switch`** (نسخه‌ی کامل)، **درخت‌ها** (Binary Tree, BST)، **Heap / PriorityQueue**، و **Trie** تمرکز دارد. این هفته وارد دنیای ساختارهای داده‌ی درختی می‌شویم که قلب مصاحبه‌های فنی است.

---

## 📅 هفته ۵ — روز ۱: Pattern Matching for switch (کامل)

### 🎓 بخش Java 17 (۳۰ دقیقه)

در Java 17 این ویژگی **preview** است و باید با `--enable-preview` کامپایل شود. در Java 21 رسماً stable شد.

**انواع pattern:**

**۱. Type Pattern:**
```java
static String describe(Object obj) {
    return switch (obj) {
        case Integer i -> "int: " + i;
        case String s -> "string: " + s;
        case null -> "null!";
        default -> "unknown";
    };
}
```

**۲. Guarded Pattern (با `when`):**
```java
static String classify(Object obj) {
    return switch (obj) {
        case Integer i when i < 0 -> "negative";
        case Integer i when i == 0 -> "zero";
        case Integer i -> "positive";
        default -> "other";
    };
}
```

**۳. Record Deconstruction Pattern (Java 21 stable، 17 preview):**
```java
record Point(int x, int y) {}

static String quadrant(Object obj) {
    return switch (obj) {
        case Point(int x, int y) when x > 0 && y > 0 -> "Q1";
        case Point(int x, int y) when x < 0 && y > 0 -> "Q2";
        case Point(int x, int y) when x < 0 && y < 0 -> "Q3";
        case Point(int x, int y) when x > 0 && y < 0 -> "Q4";
        case Point(int x, int y) when x == 0 || y == 0 -> "axis";
        default -> "?";
    };
}
```

**۴. Null Handling:**
```java
switch (obj) {
    case null -> "null!";
    case String s -> "string";
    default -> "other";
}
```

**۵. Nested Patterns:**
```java
record Line(Point start, Point end) {}

switch (shape) {
    case Line(Point(var x1, var y1), Point(var x2, var y2)) -> 
        Math.sqrt(Math.pow(x2-x1, 2) + Math.pow(y2-y1, 2));
    default -> 0;
}
```

**نکته‌ی مصاحبه:** Pattern Matching + Sealed + Record یک trilogy است که جایگزین Visitor Pattern می‌شود. اگر بتوانی در مصاحبه این را نشان بدهی، امتیاز بزرگی می‌گیری.

**نکات مهم:**
- در Java 17 preview، `when` استفاده می‌شود (در Java 21 هم `when`).
- Exhaustiveness: اگر selector از نوع sealed باشد، `default` لازم نیست.
- Dominance: ترتیب patternها مهم است (خاص‌تر اول).

### 🧩 بخش DSA (۶۰ دقیقه) — Invert Binary Tree

**مسئله:** یک درخت دودویی را معکوس کن (آینه‌ای).

**تعریف:**
```java
class TreeNode {
    int val;
    TreeNode left, right;
    TreeNode(int val) { this.val = val; }
    TreeNode(int val, TreeNode left, TreeNode right) {
        this.val = val; this.left = left; this.right = right;
    }
}
```

**راه‌حل recursive:**
```java
public TreeNode invertTree(TreeNode root) {
    if (root == null) return null;
    var left = invertTree(root.left);
    var right = invertTree(root.right);
    root.left = right;
    root.right = left;
    return root;
}
```

**راه‌حل iterative (BFS):**
```java
public TreeNode invertTree(TreeNode root) {
    if (root == null) return null;
    var queue = new ArrayDeque<TreeNode>();
    queue.offer(root);
    while (!queue.isEmpty()) {
        var node = queue.poll();
        var temp = node.left;
        node.left = node.right;
        node.right = temp;
        if (node.left != null) queue.offer(node.left);
        if (node.right != null) queue.offer(node.right);
    }
    return root;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(h) (h ارتفاع)
- **الگو:** Tree DFS/BFS

### ✍️ تمرین
یک `sealed interface Tree` با `record Leaf`, `record Node` بساز و `invert` را با Pattern Matching بنویس.

---

## 📅 روز ۲: Binary Tree — پیمایش‌ها

### 🎓 بخش Java 17 (۳۰ دقیقه)

**چهار پیمایش اصلی:**

**۱. Inorder (چپ → ریشه → راست):**
```java
public List<Integer> inorder(TreeNode root) {
    var result = new ArrayList<Integer>();
    inorderHelper(root, result);
    return result;
}

private void inorderHelper(TreeNode node, List<Integer> result) {
    if (node == null) return;
    inorderHelper(node.left, result);
    result.add(node.val);
    inorderHelper(node.right, result);
}
```

**۲. Preorder (ریشه → چپ → راست):**
```java
public List<Integer> preorder(TreeNode root) {
    var result = new ArrayList<Integer>();
    var stack = new ArrayDeque<TreeNode>();
    if (root != null) stack.push(root);
    while (!stack.isEmpty()) {
        var node = stack.pop();
        result.add(node.val);
        if (node.right != null) stack.push(node.right);
        if (node.left != null) stack.push(node.left);
    }
    return result;
}
```

**۳. Postorder (چپ → راست → ریشه):**
```java
public List<Integer> postorder(TreeNode root) {
    var result = new LinkedList<Integer>();
    var stack = new ArrayDeque<TreeNode>();
    if (root != null) stack.push(root);
    while (!stack.isEmpty()) {
        var node = stack.pop();
        result.addFirst(node.val); // معکوس preorder
        if (node.left != null) stack.push(node.left);
        if (node.right != null) stack.push(node.right);
    }
    return result;
}
```

**۴. Level-order (BFS):**
```java
public List<List<Integer>> levelOrder(TreeNode root) {
    var result = new ArrayList<List<Integer>>();
    if (root == null) return result;
    var queue = new ArrayDeque<TreeNode>();
    queue.offer(root);
    while (!queue.isEmpty()) {
        var levelSize = queue.size();
        var level = new ArrayList<Integer>();
        for (var i = 0; i < levelSize; i++) {
            var node = queue.poll();
            level.add(node.val);
            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        result.add(level);
    }
    return result;
}
```

**Morris Traversal (O(1) فضا):**
```java
public List<Integer> inorderMorris(TreeNode root) {
    var result = new ArrayList<Integer>();
    var curr = root;
    while (curr != null) {
        if (curr.left == null) {
            result.add(curr.val);
            curr = curr.right;
        } else {
            var predecessor = curr.left;
            while (predecessor.right != null && predecessor.right != curr) {
                predecessor = predecessor.right;
            }
            if (predecessor.right == null) {
                predecessor.right = curr;
                curr = curr.left;
            } else {
                predecessor.right = null;
                result.add(curr.val);
                curr = curr.right;
            }
        }
    }
    return result;
}
```

**نکته‌ی مصاحبه:** Morris Traversal یک تکنیک O(1) فضا است که در مصاحبه‌های سخت پرسیده می‌شود. اگر بلد باشی، امتیاز می‌گیری.

### 🧩 بخش DSA (۶۰ دقیقه) — Maximum Depth of Binary Tree

**مسئله:** بیشترین عمق درخت.

```java
public int maxDepth(TreeNode root) {
    if (root == null) return 0;
    return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
}
```

**نسخه‌ی iterative (BFS):**
```java
public int maxDepth(TreeNode root) {
    if (root == null) return 0;
    var queue = new ArrayDeque<TreeNode>();
    queue.offer(root);
    var depth = 0;
    while (!queue.isEmpty()) {
        depth++;
        var size = queue.size();
        for (var i = 0; i < size; i++) {
            var node = queue.poll();
            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
    }
    return depth;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(h) recursive / O(w) BFS
- **الگو:** Tree DFS/BFS

### ✍️ تمرین
مسائل Same Tree و Symmetric Tree را با recursive و iterative حل کن.

---

## 📅 روز ۳: Binary Search Tree (BST)

### 🎓 بخش Java 17 (۳۰ دقیقه)

**BST Property:** برای هر گره، همه‌ی مقادیر چپ کوچک‌تر و همه‌ی مقادیر راست بزرگ‌تر هستند.

**Insert:**
```java
public TreeNode insert(TreeNode root, int val) {
    if (root == null) return new TreeNode(val);
    if (val < root.val) root.left = insert(root.left, val);
    else if (val > root.val) root.right = insert(root.right, val);
    return root;
}
```

**Search:**
```java
public TreeNode search(TreeNode root, int val) {
    var curr = root;
    while (curr != null) {
        if (curr.val == val) return curr;
        curr = (val < curr.val) ? curr.left : curr.right;
    }
    return null;
}
```

**Delete (سه حالت):**
```java
public TreeNode delete(TreeNode root, int val) {
    if (root == null) return null;
    if (val < root.val) root.left = delete(root.left, val);
    else if (val > root.val) root.right = delete(root.right, val);
    else {
        // حالت ۱ و ۲: صفر یا یک فرزند
        if (root.left == null) return root.right;
        if (root.right == null) return root.left;
        // حالت ۳: دو فرزند — جانشین inorder
        var successor = findMin(root.right);
        root.val = successor.val;
        root.right = delete(root.right, successor.val);
    }
    return root;
}

private TreeNode findMin(TreeNode node) {
    while (node.left != null) node = node.left;
    return node;
}
```

**Validate BST (با بازه):**
```java
public boolean isValidBST(TreeNode root) {
    return validate(root, Long.MIN_VALUE, Long.MAX_VALUE);
}

private boolean validate(TreeNode node, long min, long max) {
    if (node == null) return true;
    if (node.val <= min || node.val >= max) return false;
    return validate(node.left, min, node.val)
        && validate(node.right, node.val, max);
}
```

**نکته:** `validate` با `long` کار می‌کند تا مقادیر `Integer.MIN_VALUE` و `MAX_VALUE` مشکل نسازند.

**نکته‌ی مصاحبه:** BST معتبر = inorder traversal صعودی. یک راه ساده‌تر ولی O(n) فضا همین است.

### 🧩 بخش DSA (۶۰ دقیقه) — Validate BST

**مسئله:** آیا درخت یک BST معتبر است؟

**راه‌حل ۱ — با بازه (بهترین):**
```java
public boolean isValidBST(TreeNode root) {
    return validate(root, null, null);
}

private boolean validate(TreeNode node, Integer min, Integer max) {
    if (node == null) return true;
    if ((min != null && node.val <= min) || (max != null && node.val >= max)) {
        return false;
    }
    return validate(node.left, min, node.val)
        && validate(node.right, node.val, max);
}
```

**راه‌حل ۲ — Inorder:**
```java
public boolean isValidBST(TreeNode root) {
    var prev = new TreeNode[1]; // آرایه برای mutable در lambda
    return inorder(root, prev);
}

private boolean inorder(TreeNode node, TreeNode[] prev) {
    if (node == null) return true;
    if (!inorder(node.left, prev)) return false;
    if (prev[0] != null && prev[0].val >= node.val) return false;
    prev[0] = node;
    return inorder(node.right, prev);
}
```

- **پیچیدگی:** زمان O(n)، فضا O(h)
- **الگو:** Tree DFS + Bounds

**نکته:** صرفاً چک کردن `node.left.val < node.val < node.right.val` **کافی نیست**. باید بازه‌ی کل زیردرخت را چک کنی.

### ✍️ تمرین
مسئله‌ی Kth Smallest Element in a BST را با inorder حل کن.

---

## 📅 روز ۴: Heap و PriorityQueue

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Heap Property:**
- **Min-Heap:** هر والد ≤ فرزندان (ریشه کوچک‌ترین)
- **Max-Heap:** هر والد ≥ فرزندان (ریشه بزرگ‌ترین)

**PriorityQueue در جاوا:**
```java
// Min-heap (پیش‌فرض)
var minHeap = new PriorityQueue<Integer>();
minHeap.offer(3); minHeap.offer(1); minHeap.offer(2);
minHeap.poll(); // 1

// Max-heap
var maxHeap = new PriorityQueue<Integer>(Comparator.reverseOrder());

// با Comparator سفارشی
var bySalary = new PriorityQueue<Employee>(
    Comparator.comparingDouble(Employee::salary)
);

// از Collection
var heap = new PriorityQueue<>(List.of(3, 1, 2));
```

**پیاده‌سازی Min-Heap از صفر:**
```java
public class MinHeap {
    private int[] data = new int[16];
    private int size = 0;
    
    public void offer(int val) {
        if (size == data.length) data = Arrays.copyOf(data, size * 2);
        data[size] = val;
        siftUp(size++);
    }
    
    public int poll() {
        if (size == 0) throw new NoSuchElementException();
        var min = data[0];
        data[0] = data[--size];
        siftDown(0);
        return min;
    }
    
    public int peek() {
        if (size == 0) throw new NoSuchElementException();
        return data[0];
    }
    
    private void siftUp(int i) {
        while (i > 0) {
            var parent = (i - 1) / 2;
            if (data[parent] <= data[i]) break;
            swap(parent, i);
            i = parent;
        }
    }
    
    private void siftDown(int i) {
        while (true) {
            var left = 2 * i + 1;
            var right = 2 * i + 2;
            var smallest = i;
            if (left < size && data[left] < data[smallest]) smallest = left;
            if (right < size && data[right] < data[smallest]) smallest = right;
            if (smallest == i) break;
            swap(i, smallest);
            i = smallest;
        }
    }
    
    private void swap(int i, int j) {
        var t = data[i]; data[i] = data[j]; data[j] = t;
    }
}
```

**Heapify — ساخت heap از آرایه در O(n):**
```java
public void heapify(int[] arr) {
    var n = arr.length;
    for (var i = n / 2 - 1; i >= 0; i--) {
        siftDown(arr, n, i);
    }
}
```

**نکته‌ی مصاحبه:** `PriorityQueue` در جاوا thread-safe نیست. برای نسخه‌ی thread-safe از `PriorityBlockingQueue` استفاده کن.

**مقایسه‌ی Heap با TreeMap:**
- `PriorityQueue`: فقط min/max دسترسی، O(log n) insert/poll
- `TreeMap`: کلیدها مرتب، O(log n) همه عملیات

### 🧩 بخش DSA (۶۰ دقیقه) — Kth Largest Element

**مسئله:** k-امین بزرگ‌ترین عنصر.

**راه‌حل — Min-Heap با اندازه k:**
```java
public int findKthLargest(int[] nums, int k) {
    var heap = new PriorityQueue<Integer>();
    for (var n : nums) {
        heap.offer(n);
        if (heap.size() > k) heap.poll();
    }
    return heap.peek();
}
```

- **پیچیدگی:** زمان O(n log k)، فضا O(k)
- **الگو:** Heap

**بهینه‌تر — Quick Select:** (در هفته ۴ دیدیم)

**نکته:** برای k کوچک، Heap بهتر است. برای k بزرگ، Quick Select.

### ✍️ تمرین
مسئله‌ی Top K Frequent Words را با Heap و Comparator حل کن.

---

## 📅 روز ۵: Tree — مسائل سطح متوسط

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Lowest Common Ancestor (LCA):**
```java
public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
    if (root == null || root == p || root == q) return root;
    var left = lowestCommonAncestor(root.left, p, q);
    var right = lowestCommonAncestor(root.right, p, q);
    if (left != null && right != null) return root;
    return (left != null) ? left : right;
}
```

**Binary Tree Paths:**
```java
public List<String> binaryTreePaths(TreeNode root) {
    var result = new ArrayList<String>();
    if (root != null) dfs(root, "", result);
    return result;
}

private void dfs(TreeNode node, String path, List<String> result) {
    var newPath = path.isEmpty() ? String.valueOf(node.val) : path + "->" + node.val;
    if (node.left == null && node.right == null) {
        result.add(newPath);
        return;
    }
    if (node.left != null) dfs(node.left, newPath, result);
    if (node.right != null) dfs(node.right, newPath, result);
}
```

**نسخه‌ی Java 17 idiom — با `record` و `switch`:**
```java
public List<String> binaryTreePaths(TreeNode root) {
    return paths(root, "");
}

private List<String> paths(TreeNode node, String prefix) {
    if (node == null) return List.of();
    var current = prefix.isEmpty() 
        ? String.valueOf(node.val) 
        : prefix + "->" + node.val;
    if (node.left == null && node.right == null) return List.of(current);
    return Stream.concat(
        paths(node.left, current).stream(),
        paths(node.right, current).stream()
    ).toList();
}
```

**نکته:** نسخه‌ی Stream-based elegant است ولی برای درخت‌های بزرگ overhead دارد. در مصاحبه، نسخه‌ی iterative یا recursive ساده را ترجیح بده.

### 🧩 بخش DSA (۶۰ دقیقه) — Binary Tree Level Order Traversal

**مسئله:** درخت را سطح‌به‌سطح چاپ کن.

```java
public List<List<Integer>> levelOrder(TreeNode root) {
    var result = new ArrayList<List<Integer>>();
    if (root == null) return result;
    var queue = new ArrayDeque<TreeNode>();
    queue.offer(root);
    while (!queue.isEmpty()) {
        var size = queue.size();
        var level = new ArrayList<Integer>(size);
        for (var i = 0; i < size; i++) {
            var node = queue.poll();
            level.add(node.val);
            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        result.add(level);
    }
    return result;
}
```

**نسخه‌ی Zigzag:**
```java
public List<List<Integer>> zigzagLevelOrder(TreeNode root) {
    var result = new ArrayList<List<Integer>>();
    if (root == null) return result;
    var queue = new ArrayDeque<TreeNode>();
    queue.offer(root);
    var leftToRight = true;
    while (!queue.isEmpty()) {
        var size = queue.size();
        var level = new LinkedList<Integer>();
        for (var i = 0; i < size; i++) {
            var node = queue.poll();
            if (leftToRight) level.addLast(node.val);
            else level.addFirst(node.val);
            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        result.add(level);
        leftToRight = !leftToRight;
    }
    return result;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(w) (w پهنای درخت)
- **الگو:** BFS

### ✍️ تمرین
مسائل Right Side View و Average of Levels را با BFS حل کن.

---

## 📅 روز ۶: Trie (مقدمه)

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Trie** (درخت پیشوندی) برای ذخیره و جستجوی رشته‌ها. هر گره نماینده‌ی یک کاراکتر.

**پیاده‌سازی:**
```java
public class Trie {
    private static class Node {
        Node[] children = new Node[26];
        boolean isEnd;
    }
    
    private final Node root = new Node();
    
    public void insert(String word) {
        var curr = root;
        for (var c : word.toCharArray()) {
            var idx = c - 'a';
            if (curr.children[idx] == null) {
                curr.children[idx] = new Node();
            }
            curr = curr.children[idx];
        }
        curr.isEnd = true;
    }
    
    public boolean search(String word) {
        var node = find(word);
        return node != null && node.isEnd;
    }
    
    public boolean startsWith(String prefix) {
        return find(prefix) != null;
    }
    
    private Node find(String s) {
        var curr = root;
        for (var c : s.toCharArray()) {
            var idx = c - 'a';
            if (curr.children[idx] == null) return null;
            curr = curr.children[idx];
        }
        return curr;
    }
}
```

**نسخه‌ی Java 17 idiom — با `record` و `HashMap` برای یونیکد:**
```java
public class Trie {
    private static final class Node {
        final Map<Character, Node> children = new HashMap<>();
        boolean isEnd;
    }
    
    private final Node root = new Node();
    
    public void insert(String word) {
        var curr = root;
        for (var c : word.toCharArray()) {
            curr = curr.children.computeIfAbsent(c, k -> new Node());
        }
        curr.isEnd = true;
    }
    // ...
}
```

**پیچیدگی:**
- Insert: O(m) (m طول کلمه)
- Search: O(m)
- Space: O(total characters × alphabet)

**کاربردها:**
- Autocomplete
- Spell checker
- IP routing
- Word search (Boggle)

**نکته‌ی مصاحبه:** Trie برای مسائل prefix-based عالیه. اگر مسئله "پیشوند مشترک" یا "جستجوی کلمه" داشت، به Trie فکر کن.

### 🧩 بخش DSA (۶۰ دقیقه) — Implement Trie (Prefix Tree)

**مسئله:** Trie را پیاده کن (LeetCode 208).

```java
class Trie {
    private final TrieNode root;
    
    public Trie() {
        root = new TrieNode();
    }
    
    public void insert(String word) {
        var node = root;
        for (var c : word.toCharArray()) {
            if (node.children[c - 'a'] == null) {
                node.children[c - 'a'] = new TrieNode();
            }
            node = node.children[c - 'a'];
        }
        node.isEnd = true;
    }
    
    public boolean search(String word) {
        var node = searchNode(word);
        return node != null && node.isEnd;
    }
    
    public boolean startsWith(String prefix) {
        return searchNode(prefix) != null;
    }
    
    private TrieNode searchNode(String s) {
        var node = root;
        for (var c : s.toCharArray()) {
            if (node.children[c - 'a'] == null) return null;
            node = node.children[c - 'a'];
        }
        return node;
    }
    
    private static class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean isEnd;
    }
}
```

- **پیچیدگی:** insert/search O(m)، فضا O(n·m)
- **الگو:** Trie

### ✍️ تمرین
مسئله‌ی `Word Dictionary with Wildcards` را با Trie حل کن (جستجو با `.`).

---

## 📅 روز ۷: مرور + پروژه

### 🎯 کارهای امروز

1. **مرور Pattern Matching for switch**: type, guarded, record deconstruction
2. **مرور Tree**: traversals, BST, LCA
3. **مرور Heap**: PriorityQueue, heapify, Kth
4. **مرور Trie**: insert, search, startsWith
5. **بازنویسی DSA**:
    - Validate BST (دو رویکرد)
    - Level Order Traversal
    - Implement Trie
6. **Mock Interview**: با تایمر ۴۵ دقیقه، `Lowest Common Ancestor` را حل کن.
7. **پروژه‌ی هفته: Autocomplete System**

### 🎁 پروژه‌ی هفته: Autocomplete System

یک سیستم autocomplete با Trie که کلمات را ذخیره و بر اساس prefix پیشنهاد می‌دهد.

```java
public class AutocompleteSystem {
    
    private static final class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean isEnd;
    }
    
    private final TrieNode root = new TrieNode();
    
    public void insert(String word) {
        var node = root;
        for (var c : word.toCharArray()) {
            var idx = c - 'a';
            if (node.children[idx] == null) {
                node.children[idx] = new TrieNode();
            }
            node = node.children[idx];
        }
        node.isEnd = true;
    }
    
    public List<String> suggest(String prefix) {
        var node = findNode(prefix);
        if (node == null) return List.of();
        var result = new ArrayList<String>();
        collect(prefix, node, result);
        return result;
    }
    
    private TrieNode findNode(String prefix) {
        var node = root;
        for (var c : prefix.toCharArray()) {
            var idx = c - 'a';
            if (node.children[idx] == null) return null;
            node = node.children[idx];
        }
        return node;
    }
    
    private void collect(String prefix, TrieNode node, List<String> result) {
        if (node.isEnd) result.add(prefix);
        for (var i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                collect(prefix + (char) ('a' + i), node.children[i], result);
            }
        }
    }
    
    public static void main(String[] args) {
        var ac = new AutocompleteSystem();
        ac.insert("apple");
        ac.insert("app");
        ac.insert("application");
        ac.insert("banana");
        ac.insert("band");
        
        System.out.println(ac.suggest("app"));
        // [app, apple, application]
        System.out.println(ac.suggest("ban"));
        // [banana, band]
    }
}
```

**توسعه‌ی اختیاری:**
- ذخیره‌ی frequency و مرتب‌سازی بر اساس آن
- Top K suggestions (با Heap)
- ذخیره/بارگذاری از فایل
- Case-insensitive
- پشتیبانی از یونیکد

### 📝 چک‌لیست پایان هفته

- [ ] Pattern Matching for switch با guarded pattern نوشته‌ام
- [ ] Record deconstruction را تست کرده‌ام
- [ ] هر چهار traversal درخت را پیاده کرده‌ام
- [ ] BST را با insert/delete/search پیاده کرده‌ام
- [ ] `MinHeap` را از صفر نوشته‌ام
- [ ] `PriorityQueue` با Comparator سفارشی استفاده کرده‌ام
- [ ] `Trie` را پیاده کرده‌ام
- [ ] ۷ مسئله‌ی DSA را حل کرده‌ام
- [ ] پروژه‌ی Autocomplete System را کامل کرده‌ام
- [ ] Mock Interview انجام داده‌ام

---

## 📊 آمار پایان هفته ۵

| مورد | تعداد |
|---|---|
| ویژگی‌های Java 17 | ۲ |
| ساختارهای داده | ۳ (Tree, Heap, Trie) |
| مسائل DSA | ۷ |
| پروژه | ۱ |
| Mock Interview | ۱ |
| **مجموع مسائل تا الان** | **۳۵** |
| **مجموع ویژگی‌ها تا الان** | **۲۲** |

---

## 💡 نکات مهم برای هفته ۶

هفته‌ی بعد می‌رویم سراغ:
- **Graph**: نمایش، BFS، DFS، Topological Sort
- **Union-Find**: پیاده‌سازی و کاربردها
- **Dijkstra**: کوتاه‌ترین مسیر
- **Module System و مهاجرت Java 8 → 17**

اگر خواستی، می‌توانم:
- **هفته‌ی ششم** را با همین سطح جزئیات بنویسم
- یک **پروژه‌ی Maven کامل** با تمام کدهای پنج هفته بسازم
- یک **آزمون خودارزیابی** برای مرور پنج هفته‌ی گذشته طراحی کنم

کدام را اول شروع کنیم؟

</div>



<!-- SOURCE: week6.md -->
# File: week6.md

# File: /pragraming/javaCore/java17/doc/week6.md

عالی! هفته‌ی ششم روی **گراف** (BFS, DFS, Topological Sort)، **Union-Find**، **Dijkstra**، و **Module System + مهاجرت Java 8 → 17** تمرکز دارد. این هفته سنگین‌ترین هفته از نظر DSA است، ولی چون پایه‌ی خوبی داری، از پسش برمی‌آیی.

---

## 📅 هفته ۶ — روز ۱: نمایش گراف و BFS

### 🎓 بخش Java 17 (۳۰ دقیقه)

**دو روش نمایش گراف:**

**۱. Adjacency List (برای گراف‌های sparse):**
```java
// گراف بدون وزن
Map<Integer, List<Integer>> graph = new HashMap<>();

// اضافه کردن یال
graph.computeIfAbsent(1, k -> new ArrayList<>()).add(2);
graph.computeIfAbsent(2, k -> new ArrayList<>()).add(1);

// یا با آرایه (اگر گره‌ها ۰..n-1 هستند)
List<List<Integer>> adj = new ArrayList<>();
for (var i = 0; i < n; i++) adj.add(new ArrayList<>());
adj.get(0).add(1);
adj.get(1).add(0);
```

**۲. Adjacency Matrix (برای گراف‌های dense):**
```java
int[][] matrix = new int[n][n];
matrix[0][1] = 1; // یال از ۰ به ۱
matrix[1][0] = 1; // دوطرفه
```

**مقایسه:**

| ویژگی | Adjacency List | Adjacency Matrix |
|---|---|---|
| فضا | O(V + E) | O(V²) |
| بررسی یال | O(degree) | O(1) |
| iterate روی همسایه‌ها | O(degree) | O(V) |
| مناسب برای | Sparse | Dense |

**ساخت گراف از edge list با Stream (Java 17 idiom):**
```java
record Edge(int from, int to) {}

var edges = List.of(
    new Edge(0, 1), new Edge(1, 2), new Edge(2, 0)
);

var graph = edges.stream()
    .collect(Collectors.groupingBy(
        Edge::from,
        Collectors.mapping(Edge::to, Collectors.toList())
    ));
```

**نکته‌ی مصاحبه:** در مصاحبه، معمولاً `Map<Integer, List<Integer>>` یا `List<List<Integer>>` کافی است. اگر وزن داشت، `Map<Integer, List<int[]>>` یا `List<List<int[]>>` با `[neighbor, weight]`.

### 🧩 بخش DSA (۶۰ دقیقه) — BFS

**الگوی BFS:**
```java
public void bfs(Map<Integer, List<Integer>> graph, int start) {
    var visited = new HashSet<Integer>();
    var queue = new ArrayDeque<Integer>();
    queue.offer(start);
    visited.add(start);
    
    while (!queue.isEmpty()) {
        var node = queue.poll();
        System.out.println(node);
        for (var neighbor : graph.getOrDefault(node, List.of())) {
            if (!visited.contains(neighbor)) {
                visited.add(neighbor);
                queue.offer(neighbor);
            }
        }
    }
}
```

**BFS با فاصله (level):**
```java
public Map<Integer, Integer> bfsWithDistance(
        Map<Integer, List<Integer>> graph, int start) {
    var dist = new HashMap<Integer, Integer>();
    var queue = new ArrayDeque<Integer>();
    dist.put(start, 0);
    queue.offer(start);
    
    while (!queue.isEmpty()) {
        var node = queue.poll();
        for (var neighbor : graph.getOrDefault(node, List.of())) {
            if (!dist.containsKey(neighbor)) {
                dist.put(neighbor, dist.get(node) + 1);
                queue.offer(neighbor);
            }
        }
    }
    return dist;
}
```

**نکته:** BFS کوتاه‌ترین مسیر را در گراف **بدون وزن** پیدا می‌کند. برای گراف وزن‌دار، Dijkstra لازم است.

### 🧩 مسئله — Number of Islands

**مسئله:** ماتریس ۰/۱. تعداد جزیره‌ها را بشمار.

```java
public int numIslands(char[][] grid) {
    if (grid == null || grid.length == 0) return 0;
    var rows = grid.length;
    var cols = grid[0].length;
    var count = 0;
    
    for (var r = 0; r < rows; r++) {
        for (var c = 0; c < cols; c++) {
            if (grid[r][c] == '1') {
                count++;
                bfs(grid, r, c);
            }
        }
    }
    return count;
}

private void bfs(char[][] grid, int r, int c) {
    var rows = grid.length;
    var cols = grid[0].length;
    var queue = new ArrayDeque<int[]>();
    queue.offer(new int[]{r, c});
    grid[r][c] = '0';
    
    int[][] dirs = {{1,0}, {-1,0}, {0,1}, {0,-1}};
    
    while (!queue.isEmpty()) {
        var cell = queue.poll();
        for (var d : dirs) {
            var nr = cell[0] + d[0];
            var nc = cell[1] + d[1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols 
                    && grid[nr][nc] == '1') {
                grid[nr][nc] = '0';
                queue.offer(new int[]{nr, nc});
            }
        }
    }
}
```

- **پیچیدگی:** زمان O(rows × cols)، فضا O(min(rows, cols))
- **الگو:** BFS/DFS روی Grid

### ✍️ تمرین
مسئله‌ی `Rotting Oranges` را با BFS multi-source حل کن.

---

## 📅 روز ۲: DFS و Topological Sort

### 🎓 بخش Java 17 (۳۰ دقیقه)

**DFS recursive:**
```java
public void dfs(Map<Integer, List<Integer>> graph, int node, Set<Integer> visited) {
    if (visited.contains(node)) return;
    visited.add(node);
    System.out.println(node);
    for (var neighbor : graph.getOrDefault(node, List.of())) {
        dfs(graph, neighbor, visited);
    }
}
```

**DFS iterative:**
```java
public void dfsIterative(Map<Integer, List<Integer>> graph, int start) {
    var visited = new HashSet<Integer>();
    var stack = new ArrayDeque<Integer>();
    stack.push(start);
    
    while (!stack.isEmpty()) {
        var node = stack.pop();
        if (visited.contains(node)) continue;
        visited.add(node);
        System.out.println(node);
        for (var neighbor : graph.getOrDefault(node, List.of())) {
            if (!visited.contains(neighbor)) {
                stack.push(neighbor);
            }
        }
    }
}
```

**Topological Sort (Kahn's Algorithm — BFS):**
```java
public List<Integer> topoSort(int n, int[][] edges) {
    var graph = new HashMap<Integer, List<Integer>>();
    var indegree = new int[n];
    
    for (var e : edges) {
        graph.computeIfAbsent(e[0], k -> new ArrayList<>()).add(e[1]);
        indegree[e[1]]++;
    }
    
    var queue = new ArrayDeque<Integer>();
    for (var i = 0; i < n; i++) {
        if (indegree[i] == 0) queue.offer(i);
    }
    
    var result = new ArrayList<Integer>();
    while (!queue.isEmpty()) {
        var node = queue.poll();
        result.add(node);
        for (var neighbor : graph.getOrDefault(node, List.of())) {
            if (--indegree[neighbor] == 0) {
                queue.offer(neighbor);
            }
        }
    }
    
    return result.size() == n ? result : List.of(); // cycle detection
}
```

**Topological Sort (DFS-based):**
```java
public List<Integer> topoSortDFS(int n, int[][] edges) {
    var graph = new HashMap<Integer, List<Integer>>();
    for (var e : edges) {
        graph.computeIfAbsent(e[0], k -> new ArrayList<>()).add(e[1]);
    }
    
    var visited = new boolean[n];
    var stack = new ArrayDeque<Integer>();
    
    for (var i = 0; i < n; i++) {
        if (!visited[i]) dfsTopo(graph, i, visited, stack);
    }
    
    var result = new ArrayList<Integer>();
    while (!stack.isEmpty()) result.add(stack.pop());
    return result;
}

private void dfsTopo(Map<Integer, List<Integer>> graph, int node,
                     boolean[] visited, ArrayDeque<Integer> stack) {
    visited[node] = true;
    for (var neighbor : graph.getOrDefault(node, List.of())) {
        if (!visited[neighbor]) dfsTopo(graph, neighbor, visited, stack);
    }
    stack.push(node);
}
```

**نکته‌ی مصاحبه:** Topological Sort فقط روی **DAG** (Directed Acyclic Graph) کار می‌کند. اگر گراف cycle داشته باشد، Topological Sort وجود ندارد. Kahn's Algorithm برای cycle detection عالی است (اگر نتیجه < n باشد، cycle دارد).

### 🧩 مسئله — Course Schedule

**مسئله:** `numCourses` و `prerequisites`. آیا می‌توانی همه‌ی دوره‌ها را بگیری؟

```java
public boolean canFinish(int numCourses, int[][] prerequisites) {
    var graph = new HashMap<Integer, List<Integer>>();
    var indegree = new int[numCourses];
    
    for (var p : prerequisites) {
        graph.computeIfAbsent(p[1], k -> new ArrayList<>()).add(p[0]);
        indegree[p[0]]++;
    }
    
    var queue = new ArrayDeque<Integer>();
    for (var i = 0; i < numCourses; i++) {
        if (indegree[i] == 0) queue.offer(i);
    }
    
    var count = 0;
    while (!queue.isEmpty()) {
        var node = queue.poll();
        count++;
        for (var neighbor : graph.getOrDefault(node, List.of())) {
            if (--indegree[neighbor] == 0) queue.offer(neighbor);
        }
    }
    
    return count == numCourses;
}
```

- **پیچیدگی:** زمان O(V + E)، فضا O(V + E)
- **الگو:** Topological Sort / Cycle Detection

### ✍️ تمرین
مسئله‌ی `Course Schedule II` را حل کن (بازگرداندن ترتیب).

---

## 📅 روز ۳: Union-Find (Disjoint Set Union)

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Union-Find** برای مدیریت مجموعه‌های جدا از هم. دو عملیات اصلی:
- `find(x)`: ریشه‌ی مجموعه‌ی x را پیدا کن
- `union(x, y)`: دو مجموعه را ادغام کن

**پیاده‌سازی با Path Compression + Union by Rank:**
```java
public class UnionFind {
    private final int[] parent;
    private final int[] rank;
    private int components;
    
    public UnionFind(int n) {
        parent = new int[n];
        rank = new int[n];
        components = n;
        for (var i = 0; i < n; i++) parent[i] = i;
    }
    
    public int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]); // path compression
        }
        return parent[x];
    }
    
    public boolean union(int x, int y) {
        var rootX = find(x);
        var rootY = find(y);
        if (rootX == rootY) return false;
        
        // union by rank
        if (rank[rootX] < rank[rootY]) {
            parent[rootX] = rootY;
        } else if (rank[rootX] > rank[rootY]) {
            parent[rootY] = rootX;
        } else {
            parent[rootY] = rootX;
            rank[rootX]++;
        }
        components--;
        return true;
    }
    
    public boolean connected(int x, int y) {
        return find(x) == find(y);
    }
    
    public int getComponents() {
        return components;
    }
}
```

**پیچیدگی (با هر دو بهینه‌سازی):**
- `find`: amortized O(α(n)) ≈ O(1)
- `union`: amortized O(α(n))
- `α` تابع Ackermann معکوس است که برای هر n عملی تقریباً ≤ ۵ است.

**کاربردها:**
- Kruskal's MST
- Cycle detection در گراف بدون جهت
- Connected components
- Dynamic connectivity
- Image processing (percolation)

**نکته‌ی مصاحبه:** Union-Find با Path Compression + Union by Rank یکی از بهینه‌ترین ساختارهای داده است. اگر مسئله "components" یا "connected" داشت، به Union-Find فکر کن.

### 🧩 مسئله — Number of Connected Components

**مسئله:** `n` گره و لیست یال‌ها. تعداد components را بشمار.

```java
public int countComponents(int n, int[][] edges) {
    var uf = new UnionFind(n);
    for (var e : edges) {
        uf.union(e[0], e[1]);
    }
    return uf.getComponents();
}
```

**نسخه‌ی DFS:**
```java
public int countComponents(int n, int[][] edges) {
    var graph = new HashMap<Integer, List<Integer>>();
    for (var e : edges) {
        graph.computeIfAbsent(e[0], k -> new ArrayList<>()).add(e[1]);
        graph.computeIfAbsent(e[1], k -> new ArrayList<>()).add(e[0]);
    }
    
    var visited = new boolean[n];
    var count = 0;
    for (var i = 0; i < n; i++) {
        if (!visited[i]) {
            count++;
            dfs(graph, i, visited);
        }
    }
    return count;
}
```

- **پیچیدگی:** زمان O(V + E)، فضا O(V)
- **الگو:** Union-Find / DFS

### ✍️ تمرین
مسئله‌ی `Graph Valid Tree` را با Union-Find حل کن.

---

## 📅 روز ۴: Dijkstra و کوتاه‌ترین مسیر

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Dijkstra** برای کوتاه‌ترین مسیر در گراف **وزن‌دار با وزن غیرمنفی**.

**پیاده‌سازی با PriorityQueue:**
```java
public int[] dijkstra(int n, Map<Integer, List<int[]>> graph, int src) {
    var dist = new int[n];
    Arrays.fill(dist, Integer.MAX_VALUE);
    dist[src] = 0;
    
    var pq = new PriorityQueue<int[]>(Comparator.comparingInt(a -> a[1]));
    pq.offer(new int[]{src, 0}); // [node, dist]
    
    while (!pq.isEmpty()) {
        var curr = pq.poll();
        var node = curr[0];
        var d = curr[1];
        
        if (d > dist[node]) continue; // stale entry
        
        for (var edge : graph.getOrDefault(node, List.of())) {
            var neighbor = edge[0];
            var weight = edge[1];
            var newDist = d + weight;
            
            if (newDist < dist[neighbor]) {
                dist[neighbor] = newDist;
                pq.offer(new int[]{neighbor, newDist});
            }
        }
    }
    return dist;
}
```

**نکات مهم:**
- Dijkstra روی گراف با **وزن منفی** کار نمی‌کند (برای آن Bellman-Ford لازم است).
- `if (d > dist[node]) continue;` یک بهینه‌سازی مهم است (stale entries).
- پیچیدگی: O((V + E) log V) با binary heap.

**مقایسه‌ی الگوریتم‌های کوتاه‌ترین مسیر:**
| الگوریتم | گراف | پیچیدگی | کاربرد |
|---|---|---|---|
| BFS | بدون وزن | O(V + E) | کوتاه‌ترین مسیر |
| Dijkstra | وزن غیرمنفی | O((V+E) log V) | کوتاه‌ترین مسیر |
| Bellman-Ford | هر وزنی | O(VE) | تشخیص cycle منفی |
| Floyd-Warshall | همه جفت‌ها | O(V³) | همه جفت‌ها |

**نکته‌ی مصاحبه:** اگر در مصاحبه گراف وزن‌دار دیدی و وزن منفی نبود، Dijkstra. اگر وزن منفی بود یا می‌خواستی cycle منفی تشخیص بدهی، Bellman-Ford.

### 🧩 مسئله — Network Delay Time

**مسئله:** `times[i] = [u, v, w]`. از گره `k` پیام بفرست. چقدر طول می‌کشد تا همه‌ی گره‌ها پیام را بگیرند؟

```java
public int networkDelayTime(int[][] times, int n, int k) {
    var graph = new HashMap<Integer, List<int[]>>();
    for (var t : times) {
        graph.computeIfAbsent(t[0], x -> new ArrayList<>()).add(new int[]{t[1], t[2]});
    }
    
    var dist = new int[n + 1];
    Arrays.fill(dist, Integer.MAX_VALUE);
    dist[k] = 0;
    
    var pq = new PriorityQueue<int[]>(Comparator.comparingInt(a -> a[1]));
    pq.offer(new int[]{k, 0});
    
    while (!pq.isEmpty()) {
        var curr = pq.poll();
        var node = curr[0];
        var d = curr[1];
        if (d > dist[node]) continue;
        
        for (var edge : graph.getOrDefault(node, List.of())) {
            var newDist = d + edge[1];
            if (newDist < dist[edge[0]]) {
                dist[edge[0]] = newDist;
                pq.offer(new int[]{edge[0], newDist});
            }
        }
    }
    
    var max = 0;
    for (var i = 1; i <= n; i++) {
        if (dist[i] == Integer.MAX_VALUE) return -1;
        max = Math.max(max, dist[i]);
    }
    return max;
}
```

- **پیچیدگی:** زمان O((V + E) log V)، فضا O(V + E)
- **الگو:** Dijkstra

### ✍️ تمرین
مسئله‌ی `Path with Minimum Effort` را با Dijkstra حل کن.

---

## 📅 روز ۵: Java Modules (JPMS)

### 🎓 بخش Java 17 (۳۰ دقیقه)

**Java Platform Module System (JPMS)** در Java 9 معرفی شد و هدفش کپسوله‌سازی قوی‌تر و مدیریت وابستگی است.

**فایل `module-info.java`:**
```java
module com.example.myapp {
    requires java.base;        // پیش‌فرض
    requires java.sql;
    requires transitive java.logging; // transitive برای مصرف‌کننده‌ها
    
    exports com.example.myapp.api;
    exports com.example.myapp.model to com.example.other;
    
    opens com.example.myapp.internal to spring.core;
    
    uses com.example.myapp.spi.Plugin;
    provides com.example.myapp.spi.Plugin 
        with com.example.myapp.internal.MyPlugin;
}
```

**دستورات کلیدی:**
- `requires`: وابستگی به ماژول دیگر
- `requires transitive`: وابستگی transitive (مصرف‌کننده‌ها هم می‌بینند)
- `requires static`: وابستگی اختیاری در compile-time
- `exports`: در دسترس قرار دادن package
- `exports ... to`: در دسترس قرار دادن فقط برای ماژول‌های خاص
- `opens`: باز کردن برای reflection
- `uses` / `provides`: ServiceLoader

**مزایا:**
- کپسوله‌سازی قوی (public در ماژول = قابل دسترس از بیرون)
- تشخیص وابستگی چرخه‌ای در compile-time
- کاهش حجم JRE با `jlink`
- Startup سریع‌تر

**چالش‌ها:**
- بسیاری از کتابخانه‌ها هنوز ماژولار نشده‌اند (Automatic Modules)
- Reflection محدود شده
- پیچیدگی برای پروژه‌های کوچک

**نکته‌ی مصاحبه:** JPMS در پروژه‌های enterprise (مثل Spring Boot) معمولاً استفاده نمی‌شود ولی در مصاحبه‌های Java 17 ممکن است پرسیده شود. بدانی که چیست و چرا معرفی شد، کافی است.

### 🧩 مسئله — Number of Provinces

**مسئله:** ماتریس `isConnected`. تعداد provinces (components) را بشمار.

**راه‌حل — DFS:**
```java
public int findCircleNum(int[][] isConnected) {
    var n = isConnected.length;
    var visited = new boolean[n];
    var count = 0;
    
    for (var i = 0; i < n; i++) {
        if (!visited[i]) {
            count++;
            dfs(isConnected, visited, i);
        }
    }
    return count;
}

private void dfs(int[][] isConnected, boolean[] visited, int city) {
    visited[city] = true;
    for (var j = 0; j < isConnected.length; j++) {
        if (isConnected[city][j] == 1 && !visited[j]) {
            dfs(isConnected, visited, j);
        }
    }
}
```

**راه‌حل — Union-Find:**
```java
public int findCircleNum(int[][] isConnected) {
    var n = isConnected.length;
    var uf = new UnionFind(n);
    for (var i = 0; i < n; i++) {
        for (var j = i + 1; j < n; j++) {
            if (isConnected[i][j] == 1) uf.union(i, j);
        }
    }
    return uf.getComponents();
}
```

- **پیچیدگی:** زمان O(n²)، فضا O(n)
- **الگو:** DFS / Union-Find

### ✍️ تمرین
یک `module-info.java` ساده برای یک پروژه‌ی Maven بساز و با `mvn compile` کامپایل کن.

---

## 📅 روز ۶: مهاجرت Java 8 → 17

### 🎓 بخش Java 17 (۳۰ دقیقه)

**گام‌های مهاجرت:**

**۱. تغییر نسخه در `pom.xml`:**
```xml
<properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <maven.compiler.release>17</maven.compiler.release>
</properties>
```

**۲. کتابخانه‌های حذف‌شده که باید اضافه شوند:**
```xml
<!-- JAXB (حذف شده در Java 11) -->
<dependency>
    <groupId>jakarta.xml.bind</groupId>
    <artifactId>jakarta.xml.bind-api</artifactId>
    <version>4.0.0</version>
</dependency>

<!-- JAX-WS -->
<dependency>
    <groupId>jakarta.xml.ws</groupId>
    <artifactId>jakarta.xml.ws-api</artifactId>
    <version>4.0.0</version>
</dependency>

<!-- Activation -->
<dependency>
    <groupId>jakarta.activation</groupId>
    <artifactId>jakarta.activation-api</artifactId>
    <version>2.1.0</version>
</dependency>
```

**۳. تغییر `javax` به `jakarta`:**
- `javax.persistence.*` → `jakarta.persistence.*`
- `javax.servlet.*` → `jakarta.servlet.*`
- `javax.validation.*` → `jakarta.validation.*`

**۴. حذف APIهای منسوخ:**
- `sun.misc.Unsafe` (محدود شده)
- `javax.xml.bind.*` (حذف شده)
- `java.awt.Applet` (حذف شده)
- `SecurityManager` (منسوخ)

**۵. کپسوله‌سازی قوی JDK:**
```bash
# اگر مجبوری به API داخلی دسترسی داشته باشی
--add-opens java.base/java.lang=ALL-UNNAMED
--add-exports java.base/sun.nio.ch=ALL-UNNAMED
```

**۶. ارتقای وابستگی‌ها:**
- Spring Framework 5 → 6
- Spring Boot 2.x → 3.x
- Hibernate 5 → 6
- JUnit 4 → 5

**۷. تست:**
```bash
mvn clean test
mvn versions:display-dependency-updates
mvn versions:display-plugin-updates
```

**چک‌لیست مهاجرت:**
- [ ] JDK 17 نصب و `JAVA_HOME` تنظیم شده
- [ ] نسخه در pom/gradle به 17 تغییر کرده
- [ ] وابستگی‌های حذف‌شده اضافه شده‌اند
- [ ] `javax` → `jakarta` انجام شده
- [ ] تست‌ها پاس می‌شوند
- [ ] Performance مقایسه شده
- [ ] `jdeps` برای بررسی وابستگی‌ها اجرا شده
- [ ] `jdeprscan` برای APIهای منسوخ اجرا شده

**ابزارهای مفید:**
```bash
# بررسی وابستگی‌ها به JDK internal
jdeps --jdk-internals myapp.jar

# بررسی APIهای منسوخ
jdeprscan --release 17 myapp.jar

# بررسی سازگاری
jdeprscan --release 17 --list myapp.jar
```

**نکته‌ی مصاحبه:** اگر از تو بپرسند "چالش‌های مهاجرت از 8 به 17 چه بود؟"، این‌ها را بگو:
1. حذف JAXB/JAX-WS و نیاز به وابستگی جدید
2. `javax` → `jakarta` (مخصوصاً برای Spring Boot 3)
3. کپسوله‌سازی قوی JDK و `--add-opens`
4. ارتقای کتابخانه‌ها (Spring 5→6، Hibernate 5→6)
5. حذف `SecurityManager` و APIهای منسوخ

### 🧩 مسئله — Redundant Connection

**مسئله:** یال‌هایی که یک cycle ایجاد می‌کنند را پیدا کن.

```java
public int[] findRedundantConnection(int[][] edges) {
    var n = edges.length;
    var uf = new UnionFind(n + 1);
    
    for (var e : edges) {
        if (!uf.union(e[0], e[1])) {
            return e;
        }
    }
    return new int[]{};
}
```

- **پیچیدگی:** زمان O(n α(n)) ≈ O(n)، فضا O(n)
- **الگو:** Union-Find

### ✍️ تمرین
یک پروژه‌ی ساده‌ی Java 8 را بردار و به Java 17 مهاجرت بده. `jdeps` و `jdeprscan` را اجرا کن.

---

## 📅 روز ۷: مرور + پروژه

### 🎯 کارهای امروز

1. **مرور Graph**: BFS, DFS, Topological Sort
2. **مرور Union-Find**: پیاده‌سازی و کاربرد
3. **مرور Dijkstra**: PriorityQueue-based
4. **مرور Modules**: `module-info.java` و مهاجرت
5. **بازنویسی DSA**:
    - Number of Islands
    - Course Schedule
    - Network Delay Time
6. **Mock Interview**: با تایمر ۴۵ دقیقه، `Word Ladder` را با BFS حل کن.
7. **پروژه‌ی هفته: Graph Path Finder CLI**

### 🎁 پروژه‌ی هفته: Graph Path Finder CLI

یک برنامه که گراف را از ورودی می‌گیرد و کوتاه‌ترین مسیر را پیدا می‌کند.

```java
public class GraphPathFinder {
    
    private final Map<Integer, List<int[]>> graph = new HashMap<>();
    
    public void addEdge(int from, int to, int weight) {
        graph.computeIfAbsent(from, k -> new ArrayList<>()).add(new int[]{to, weight});
        graph.computeIfAbsent(to, k -> new ArrayList<>()).add(new int[]{from, weight});
    }
    
    public record PathResult(List<Integer> path, int distance) {}
    
    public PathResult shortestPath(int src, int dst) {
        var dist = new HashMap<Integer, Integer>();
        var prev = new HashMap<Integer, Integer>();
        var pq = new PriorityQueue<int[]>(Comparator.comparingInt(a -> a[1]));
        
        dist.put(src, 0);
        pq.offer(new int[]{src, 0});
        
        while (!pq.isEmpty()) {
            var curr = pq.poll();
            var node = curr[0];
            var d = curr[1];
            
            if (node == dst) break;
            if (d > dist.getOrDefault(node, Integer.MAX_VALUE)) continue;
            
            for (var edge : graph.getOrDefault(node, List.of())) {
                var neighbor = edge[0];
                var newDist = d + edge[1];
                if (newDist < dist.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    dist.put(neighbor, newDist);
                    prev.put(neighbor, node);
                    pq.offer(new int[]{neighbor, newDist});
                }
            }
        }
        
        if (!dist.containsKey(dst)) return new PathResult(List.of(), -1);
        
        var path = new LinkedList<Integer>();
        for (Integer at = dst; at != null; at = prev.get(at)) {
            path.addFirst(at);
        }
        return new PathResult(path, dist.get(dst));
    }
    
    public static void main(String[] args) {
        var g = new GraphPathFinder();
        g.addEdge(0, 1, 4);
        g.addEdge(0, 2, 1);
        g.addEdge(2, 1, 2);
        g.addEdge(1, 3, 1);
        g.addEdge(2, 3, 5);
        
        var result = g.shortestPath(0, 3);
        System.out.println("Path: " + result.path());
        System.out.println("Distance: " + result.distance());
        // Path: [0, 2, 1, 3]
        // Distance: 4
    }
}
```

**توسعه‌ی اختیاری:**
- پشتیبانی از گراف جهت‌دار
- Bellman-Ford برای وزن منفی
- نمایش گراف با GraphViz
- خواندن گراف از فایل
- Topological Sort روی DAG
- Union-Find برای connected components

### 📝 چک‌لیست پایان هفته

- [ ] گراف را با Adjacency List پیاده کرده‌ام
- [ ] BFS و DFS را نوشته‌ام
- [ ] Topological Sort را با هر دو روش پیاده کرده‌ام
- [ ] Union-Find را با Path Compression + Rank نوشته‌ام
- [ ] Dijkstra را با PriorityQueue پیاده کرده‌ام
- [ ] `module-info.java` را تست کرده‌ام
- [ ] یک پروژه را از Java 8 به 17 مهاجرت داده‌ام
- [ ] ۷ مسئله‌ی DSA را حل کرده‌ام
- [ ] پروژه‌ی Graph Path Finder را کامل کرده‌ام
- [ ] Mock Interview انجام داده‌ام

---

## 📊 آمار پایان هفته ۶

| مورد | تعداد |
|---|---|
| ویژگی‌های Java 17 | ۲ (Modules, Migration) |
| الگوریتم‌های گراف | ۴ (BFS, DFS, TopoSort, Dijkstra) |
| ساختارهای داده | ۱ (Union-Find) |
| مسائل DSA | ۷ |
| پروژه | ۱ |
| Mock Interview | ۱ |
| **مجموع مسائل تا الان** | **۴۲** |
| **مجموع ویژگی‌ها تا الان** | **۲۴** |

---

## 💡 نکات مهم برای هفته ۷

هفته‌ی بعد می‌رویم سراغ:
- **GC و JVM Tuning**: G1, ZGC, Heap, Metaspace
- **Profiling**: JFR, jcmd, jmap, jstack
- **Dynamic Programming**: 1D, 2D, Knapsack, LCS, LIS
- **Bit Manipulation**: مقدمه

اگر خواستی، می‌توانم:
- **هفته‌ی هفتم** را با همین سطح جزئیات بنویسم
- یک **پروژه‌ی Maven کامل** با تمام کدهای شش هفته بسازم
- یک **آزمون خودارزیابی** برای مرور شش هفته‌ی گذشته طراحی کنم

کدام را اول شروع کنیم؟

</div>



<!-- SOURCE: week7.md -->
# File: week7.md

# File: /pragraming/javaCore/java17/doc/week7.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


عالی! هفته‌ی هفتم روی **JVM و GC Tuning**، **Profiling**، و **Dynamic Programming** (قلب مصاحبه‌های سخت) تمرکز دارد. این هفته ترکیبی از عمق پلتفرمی و قدرت الگوریتمی است.


---

## 📅 هفته ۷ — روز ۱: JVM Architecture و Memory Model

### 🎓 بخش Java 17 (۳۰ دقیقه)

**ساختار JVM:**
</div>


```
┌─────────────────────────────────────┐
│         Class Loader Subsystem       │
│  (Loading → Linking → Initialization)│
├─────────────────────────────────────┤
│         Runtime Data Areas           │
│  ┌──────┐ ┌──────┐ ┌──────────────┐  │
│  │ Heap │ │Stack │ │ Metaspace    │  │
│  └──────┘ └──────┘ └──────────────┘  │
│  ┌──────────┐ ┌──────────────────┐   │
│  │PC Reg.   │ │Native Method St. │   │
│  └──────────┘ └──────────────────┘   │
├─────────────────────────────────────┤
│       Execution Engine               │
│  Interpreter | JIT | GC              │
└─────────────────────────────────────┘
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**Runtime Data Areas:**

**۱. Heap (مشترک بین threadها):**
- **Young Generation**: Eden + Survivor (S0, S1)
- **Old Generation (Tenured)**
- **نکته:** در Java 8+ PermGen حذف و به Metaspace منتقل شد.

**۲. Stack (per-thread):**
- هر thread یک stack دارد
- Frameها: Local Variables, Operand Stack, Frame Data
- اندازه‌ی پیش‌فرض: 512KB–1MB (`-Xss`)

**۳. Metaspace (Java 8+):**
- به‌جای PermGen
- در native memory، نه heap
- رشد خودکار دارد (`-XX:MaxMetaspaceSize`)

**۴. Program Counter (per-thread):**
- آدرس دستور بعدی

**۵. Native Method Stack:**
- برای متدهای native (JNI)

**مقایسه‌ی Heap و Stack:**

| ویژگی | Heap | Stack |
|---|---|---|
| اشتراک | مشترک | per-thread |
| اندازه | بزرگ | کوچک |
| سرعت | کندتر | سریع‌تر |
| مدیریت | GC | LIFO |
| خطا | OutOfMemoryError | StackOverflowError |
| ذخیره | Object, Array | primitive, reference |

**تنظیمات مهم:**
</div>


```bash
-Xms512m          # حداقل heap
-Xmx2g            # حداکثر heap
-Xss512k          # اندازه‌ی stack هر thread
-XX:MetaspaceSize=128m
-XX:MaxMetaspaceSize=256m
-XX:NewRatio=2    # نسبت Old/Young
-XX:SurvivorRatio=8 # نسبت Eden/Survivor
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**نکته‌ی مصاحبه:** اگر از تو بپرسند تفاوت Heap و Stack چیست، این جدول را بگو. اگر بپرسند PermGen چه شد، بگو در Java 8 حذف و به Metaspace منتقل شد (در native memory).

### 🧩 بخش DSA (۶۰ دقیقه) — Climbing Stairs

**مسئله:** n پله. هر بار ۱ یا ۲ پله. چند راه؟

**راه‌حل ۱ — Recursive (کند):**
</div>


```java
public int climbStairs(int n) {
    if (n <= 2) return n;
    return climbStairs(n - 1) + climbStairs(n - 2);
}
// پیچیدگی: O(2^n) — بد!
```

**راه‌حل ۲ — Memoization (Top-Down DP):**
```java
public int climbStairs(int n) {
    var memo = new int[n + 1];
    return climb(n, memo);
}

private int climb(int n, int[] memo) {
    if (n <= 2) return n;
    if (memo[n] != 0) return memo[n];
    return memo[n] = climb(n - 1, memo) + climb(n - 2, memo);
}
// پیچیدگی: O(n) زمان، O(n) فضا
```

**راه‌حل ۳ — Tabulation (Bottom-Up DP):**
```java
public int climbStairs(int n) {
    if (n <= 2) return n;
    var prev2 = 1;
    var prev1 = 2;
    for (var i = 3; i <= n; i++) {
        var curr = prev1 + prev2;
        prev2 = prev1;
        prev1 = curr;
    }
    return prev1;
}
// پیچیدگی: O(n) زمان، O(1) فضا
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


- **الگو:** DP / Fibonacci
- **نکته:** این مسئله دقیقاً Fibonacci است. سه رویکرد (recursive, memo, tabulation) را بلد باش.

### ✍️ تمرین
مسئله‌ی `Min Cost Climbing Stairs` را با هر سه رویکرد حل کن.

---

## 📅 روز ۲: GC — مفاهیم و G1

### 🎓 بخش Java 17 (۳۰ دقیقه)

**انواع GC در Java 17:**
- **Serial GC**: تک‌thread، برای برنامه‌های کوچک
- **Parallel GC**: multi-thread، throughput بالا
- **G1 GC**: پیش‌فرض از Java 9، latency-balance
- **ZGC**: latency خیلی کم (زیر ۱۰ms)، آزمایشی در 17
- **Shenandoah**: مشابه ZGC، نه در Oracle JDK

**فعال‌سازی:**
</div>


```bash
-XX:+UseSerialGC
-XX:+UseParallelGC
-XX:+UseG1GC      # پیش‌فرض
-XX:+UseZGC
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


**G1 GC — ویژگی‌ها:**
- Heap را به regionهای مساوی تقسیم می‌کند (معمولاً ۱–۳۲MB)
- Regionها Young یا Old می‌شوند (پویا)
- **Concurrent Marking**: تشخیص garbage در حالی که برنامه اجرا می‌شود
- **Mixed Collections**: هم Young و هم بخشی از Old را جمع می‌کند
- هدف: **Predictable Pause Times** با `-XX:MaxGCPauseMillis`

**G1 Phases:**
</div>


```
Young GC → Concurrent Mark → Remark → Cleanup → Mixed GC → ...
```

**تنظیمات G1:**
```bash
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200      # هدف pause
-XX:G1HeapRegionSize=16m
-XX:InitiatingHeapOccupancyPercent=45
-XX:G1NewSizePercent=5
-XX:G1MaxNewSizePercent=60
```

**مثال لاگ GC:**
```bash
java -Xlog:gc*:file=gc.log:time,uptime,level,tags -jar app.jar
```

خروجی نمونه:
```
[2.345s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 
    123M->45M(512M) 12.345ms
```
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


- `123M->45M`: قبل و بعد از GC
- `(512M)`: کل heap
- `12.345ms`: زمان pause

**نکته‌ی مصاحبه:** G1 هدفش **Predictable Pause** است، نه throughput مطلق. اگر throughput مهم‌تر است، Parallel GC. اگر latency خیلی مهم است، ZGC.

### 🧩 بخش DSA (۶۰ دقیقه) — House Robber

**مسئله:** آرایه‌ی پول خانه‌ها. نمی‌توانی دو خانه‌ی مجاور بدزدی. حداکثر چقدر؟

**راه‌حل ۱ — Memoization:**
</div>


```java
public int rob(int[] nums) {
    var memo = new int[nums.length];
    Arrays.fill(memo, -1);
    return rob(nums, 0, memo);
}

private int rob(int[] nums, int i, int[] memo) {
    if (i >= nums.length) return 0;
    if (memo[i] != -1) return memo[i];
    var robCurrent = nums[i] + rob(nums, i + 2, memo);
    var skipCurrent = rob(nums, i + 1, memo);
    return memo[i] = Math.max(robCurrent, skipCurrent);
}
```

**راه‌حل ۲ — Tabulation با O(1) فضا:**
```java
public int rob(int[] nums) {
    var prev2 = 0; // dp[i-2]
    var prev1 = 0; // dp[i-1]
    for (var n : nums) {
        var curr = Math.max(prev1, prev2 + n);
        prev2 = prev1;
        prev1 = curr;
    }
    return prev1;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** DP — House Robber

**نکته:** `curr = max(prev1, prev2 + n)` — یا خانه‌ی قبلی را رد می‌کنی یا این را می‌دزدی. کلید DP.

### ✍️ تمرین
مسئله‌ی `House Robber II` (خانه‌ها دایره‌ای) را حل کن — hint: دو بار DP روی `[0..n-2]` و `[1..n-1]`.

---

## 📅 روز ۳: ZGC، Heap Tuning، و Profiling مقدماتی

### 🎓 بخش Java 17 (۳۰ دقیقه)

**ZGC (Z Garbage Collector):**
- **هدف:** pause time زیر ۱۰ms، مستقل از heap size
- **Concurrent**: تقریباً همه‌ی کارها concurrent
- **Region-based** (مثل G1، ولی متفاوت)
- **Generational ZGC**: از Java 21 (در 17 non-generational)
- **آزمایشی در Java 17**: `-XX:+UnlockExperimentalVMOptions -XX:+UseZGC`

**فعال‌سازی ZGC:**
```bash
java -XX:+UseZGC -Xmx16g -jar app.jar
```

**مقایسه GC ها:**

| GC | Pause Target | Throughput | Heap | کاربرد |
|---|---|---|---|---|
| Serial | High | Low | Small | CLI, embedded |
| Parallel | High | High | Medium-Large | Batch |
| G1 | Medium | Medium-High | Medium-Large | General |
| ZGC | Very Low | Medium | Large | Low-latency |
| Shenandoah | Very Low | Medium | Large | Low-latency |

**ابزارهای Profiling:**

**۱. `jps` — لیست JVM processes:**
```bash
jps -lvm
```

**۲. `jcmd` — دستورات JVM:**
```bash
jcmd <pid> VM.flags              # flags فعلی
jcmd <pid> GC.heap_info          # اطلاعات heap
jcmd <pid> Thread.print          # thread dump
jcmd <pid> GC.run                # اجرای GC
jcmd <pid> JFR.start             # شروع JFR
```

**۳. `jmap` — اطلاعات heap:**
```bash
jmap -heap <pid>
jmap -histo <pid>                # histogram کلاس‌ها
jmap -dump:format=b,file=heap.hprof <pid>
```

**۴. `jstack` — thread dump:**
```bash
jstack <pid>
jstack -l <pid> > threads.txt
```

**۵. JFR (Java Flight Recorder):**
```bash
java -XX:StartFlightRecording=duration=60s,filename=rec.jfr -jar app.jar
jfr print --events GCPhasePause rec.jfr
jfr summary rec.jfr
```

**نکته‌ی مصاحبه:** اگر از تو بپرسند چطور memory leak پیدا می‌کنی، این مسیر:
1. `jcmd <pid> GC.heap_info` — ببین heap رشد می‌کند
2. `jmap -histo <pid>` — کلاس‌های پرتعداد
3. `jmap -dump:file=heap.hprof` — dump
4. تحلیل با Eclipse MAT یا JProfiler
5. `jstack` برای threadهای stuck

### 🧩 بخش DSA (۶۰ دقیقه) — Coin Change

**مسئله:** سکه‌ها با مقادیر مختلف. حداقل تعداد سکه برای رسیدن به `amount`.

**راه‌حل — Tabulation:**
```java
public int coinChange(int[] coins, int amount) {
    var dp = new int[amount + 1];
    Arrays.fill(dp, amount + 1); // "infinity"
    dp[0] = 0;
    
    for (var i = 1; i <= amount; i++) {
        for (var coin : coins) {
            if (coin <= i) {
                dp[i] = Math.min(dp[i], dp[i - coin] + 1);
            }
        }
    }
    return dp[amount] > amount ? -1 : dp[amount];
}
```

- **پیچیدگی:** زمان O(amount × coins)، فضا O(amount)
- **الگو:** Unbounded Knapsack

**نکته:** `dp[i]` = حداقل سکه برای مقدار `i`. مقدار اولیه `amount + 1` به‌عنوان "بی‌نهایت" (چون بیشترین تعداد سکه `amount` است اگر سکه‌ی ۱ داشته باشیم).

### ✍️ تمرین
مسئله‌ی `Coin Change II` (تعداد راه‌ها، نه حداقل) را حل کن.

---

## 📅 روز ۴: Dynamic Programming — Knapsack

### 🎓 بخش Java 17 (۳۰ دقیقه)

**0/1 Knapsack:** هر آیتم یا برداشته می‌شود یا نه.

**مسئله:** آیتم‌ها با weight و value. حداکثر ارزش با ظرفیت `W`.

**راه‌حل 2D:**
```java
public int knapsack(int[] weights, int[] values, int W) {
    var n = weights.length;
    var dp = new int[n + 1][W + 1];
    
    for (var i = 1; i <= n; i++) {
        for (var w = 1; w <= W; w++) {
            // نه برداشتن
            dp[i][w] = dp[i - 1][w];
            // برداشتن (اگر جا شود)
            if (weights[i - 1] <= w) {
                dp[i][w] = Math.max(dp[i][w], 
                    dp[i - 1][w - weights[i - 1]] + values[i - 1]);
            }
        }
    }
    return dp[n][W];
}
```

**بهینه‌سازی به 1D:**
```java
public int knapsack(int[] weights, int[] values, int W) {
    var dp = new int[W + 1];
    for (var i = 0; i < weights.length; i++) {
        // مهم: از W به پایین iterate کن!
        for (var w = W; w >= weights[i]; w--) {
            dp[w] = Math.max(dp[w], dp[w - weights[i]] + values[i]);
        }
    }
    return dp[W];
}
```

**نکته‌ی حیاتی:** در 0/1 Knapsack، حلقه‌ی `w` از **بالا به پایین** است. چرا؟ چون هر آیتم فقط یک بار استفاده می‌شود. اگر از پایین به بالا بروی، آیتم چند بار استفاده می‌شود (که می‌شود Unbounded Knapsack).

**Unbounded Knapsack:**
```java
for (var w = weights[i]; w <= W; w++) {  // از پایین به بالا
    dp[w] = Math.max(dp[w], dp[w - weights[i]] + values[i]);
}
```

**انواع Knapsack:**
| نوع | ترتیب حلقه | مثال |
|---|---|---|
| 0/1 | w از بالا به پایین | House Robber |
| Unbounded | w از پایین به بالا | Coin Change |
| Bounded | هر دو | محدودیت تعداد |

**نکته‌ی مصاحبه:** Knapsack یکی از پرتکرارترین الگوهای DP است. Subset Sum، Partition Equal Subset، Target Sum همگی Knapsack هستند.

### 🧩 بخش DSA (۶۰ دقیقه) — Partition Equal Subset Sum

**مسئله:** آیا می‌توان آرایه را به دو زیرمجموعه‌ی با مجموع برابر تقسیم کرد؟

```java
public boolean canPartition(int[] nums) {
    var total = Arrays.stream(nums).sum();
    if (total % 2 != 0) return false;
    var target = total / 2;
    
    var dp = new boolean[target + 1];
    dp[0] = true;
    
    for (var num : nums) {
        for (var w = target; w >= num; w--) {
            dp[w] = dp[w] || dp[w - num];
        }
    }
    return dp[target];
}
```

- **پیچیدگی:** زمان O(n × target)، فضا O(target)
- **الگو:** 0/1 Knapsack (Subset Sum)

**نکته‌ی Java 17:** از `Arrays.stream(nums).sum()` استفاده کردم. برای آرایه‌های بزرگ، `IntStream.of(nums).sum()` یا حلقه‌ی ساده سریع‌تر است.

### ✍️ تمرین
مسئله‌ی `Target Sum` را حل کن (با علامت‌های + و -).

---

## 📅 روز ۵: Longest Common Subsequence و LIS

### 🎓 بخش Java 17 (۳۰ دقیقه)

**LCS (Longest Common Subsequence):**

**مسئله:** طولانی‌ترین زیردنباله‌ی مشترک بین دو رشته.

**راه‌حل 2D:**
```java
public int longestCommonSubsequence(String text1, String text2) {
    var m = text1.length();
    var n = text2.length();
    var dp = new int[m + 1][n + 1];
    
    for (var i = 1; i <= m; i++) {
        for (var j = 1; j <= n; j++) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                dp[i][j] = dp[i - 1][j - 1] + 1;
            } else {
                dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }
    }
    return dp[m][n];
}
```

**بهینه‌سازی به 1D:**
```java
public int longestCommonSubsequence(String text1, String text2) {
    var m = text1.length();
    var n = text2.length();
    var dp = new int[n + 1];
    
    for (var i = 1; i <= m; i++) {
        var prev = 0;
        for (var j = 1; j <= n; j++) {
            var temp = dp[j];
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                dp[j] = prev + 1;
            } else {
                dp[j] = Math.max(dp[j], dp[j - 1]);
            }
            prev = temp;
        }
    }
    return dp[n];
}
```

**الگوی LCS:**
- `dp[i][j]` = LCS دو پیشوند
- اگر کاراکترها برابر: `dp[i-1][j-1] + 1`
- وگرنه: `max(dp[i-1][j], dp[i][j-1])`

**کاربردهای LCS:**
- Diff (مثل Git)
- Edit Distance
- DNA sequence alignment
- Shortest Common Supersequence

**LIS (Longest Increasing Subsequence):**

در هفته ۴ دیدیم. دو رویکرد:
- DP: O(n²)
- Binary Search: O(n log n)

**نکته‌ی مصاحبه:** LCS و LIS دو الگوی کلاسیک DP هستند. اگر مسئله "زیردنباله" یا "زیررشته" داشت، به این دو فکر کن.

### 🧩 بخش DSA (۶۰ دقیقه) — Edit Distance

**مسئله:** حداقل عملیات (insert, delete, replace) برای تبدیل `word1` به `word2`.

```java
public int minDistance(String word1, String word2) {
    var m = word1.length();
    var n = word2.length();
    var dp = new int[m + 1][n + 1];
    
    // مقدار پایه
    for (var i = 0; i <= m; i++) dp[i][0] = i;
    for (var j = 0; j <= n; j++) dp[0][j] = j;
    
    for (var i = 1; i <= m; i++) {
        for (var j = 1; j <= n; j++) {
            if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                dp[i][j] = dp[i - 1][j - 1];
            } else {
                dp[i][j] = 1 + Math.min(
                    Math.min(dp[i - 1][j],     // delete
                             dp[i][j - 1]),    // insert
                    dp[i - 1][j - 1]           // replace
                );
            }
        }
    }
    return dp[m][n];
}
```

- **پیچیدگی:** زمان O(m × n)، فضا O(m × n)
- **الگو:** DP روی رشته‌ها

**نکته:** این مسئله پایه‌ی diff و spell checker است. سه عملیات + حالت equal.

### ✍️ تمرین
مسئله‌ی `Longest Palindromic Subsequence` را با LCS حل کن (LCS رشته با معکوسش).

---

## 📅 روز ۶: Bit Manipulation

### 🎓 بخش Java 17 (۳۰ دقیقه)

**عملگرهای بیتی در جاوا:**
```java
int a = 5;   // 0101
int b = 3;   // 0011

a & b   // 0001 = 1 (AND)
a | b   // 0111 = 7 (OR)
a ^ b   // 0110 = 6 (XOR)
~a      // ...11111010 = -6 (NOT)
a << 1  // 1010 = 10 (left shift)
a >> 1  // 0010 = 2 (arithmetic right shift)
a >>> 1 // 0010 = 2 (logical right shift)
```

**Trickهای رایج:**

**۱. چک زوج/فرد:**
```java
if ((n & 1) == 0) { /* even */ }
```

**۲. چک توان ۲:**
```java
boolean isPowerOfTwo(int n) {
    return n > 0 && (n & (n - 1)) == 0;
}
```

**۳. پاک کردن کم‌ارزش‌ترین بیت ۱:**
```java
n = n & (n - 1);
```

**۴. پیدا کردن کم‌ارزش‌ترین بیت ۱:**
```java
int lowest = n & (-n);
```

**۵. شمردن بیت‌های ۱ (Brian Kernighan):**
```java
public int countBits(int n) {
    var count = 0;
    while (n != 0) {
        n &= (n - 1);
        count++;
    }
    return count;
}
```

**۶. `Integer.bitCount` (بهینه):**
```java
Integer.bitCount(7);   // 3
Integer.bitCount(-1);  // 32
```

**۷. معکوس کردن بیت‌ها:**
```java
Integer.reverse(5);   // 10100000...
Integer.reverseBytes(0x12345678);
```

**۸. Swap دو عدد بدون temp:**
```java
a ^= b;
b ^= a;
a ^= b;
```

**۹. XOR trick — پیدا کردن عدد یکتا:**
```java
public int singleNumber(int[] nums) {
    var result = 0;
    for (var n : nums) result ^= n;
    return result;
}
```

**۱۰. چک کردن بیت i:**
```java
boolean isSet = (n & (1 << i)) != 0;
```

**۱۱. ست کردن بیت i:**
```java
n |= (1 << i);
```

**۱۲. پاک کردن بیت i:**
```java
n &= ~(1 << i);
```

**۱۳. toggle بیت i:**
```java
n ^= (1 << i);
```

**نکته‌ی مصاحبه:** XOR سه ویژگی مهم دارد:
- `a ^ a = 0`
- `a ^ 0 = a`
- `a ^ b ^ a = b` (commutative)

**نکته‌ی Java 17:** `Integer.toBinaryString(n)` برای نمایش باینری. `Integer.parseInt(s, 2)` برای تبدیل.

### 🧩 بخش DSA (۶۰ دقیقه) — Single Number

**مسئله:** هر عدد دو بار تکرار شده به‌جز یکی. آن یکی را پیدا کن.

```java
public int singleNumber(int[] nums) {
    var result = 0;
    for (var n : nums) result ^= n;
    return result;
}
```

- **پیچیدگی:** زمان O(n)، فضا O(1)
- **الگو:** XOR

**نسخه‌ی پیشرفته — Single Number II (هر عدد ۳ بار):**
```java
public int singleNumber(int[] nums) {
    var ones = 0;
    var twos = 0;
    for (var n : nums) {
        ones = (ones ^ n) & ~twos;
        twos = (twos ^ n) & ~ones;
    }
    return ones;
}
```

**نسخه‌ی Single Number III (دو عدد یکتا):**
```java
public int[] singleNumber(int[] nums) {
    var xor = 0;
    for (var n : nums) xor ^= n;
    var diff = xor & (-xor); // کم‌ارزش‌ترین بیت متفاوت
    var a = 0;
    var b = 0;
    for (var n : nums) {
        if ((n & diff) == 0) a ^= n;
        else b ^= n;
    }
    return new int[]{a, b};
}
```

### ✍️ تمرین
مسائل `Counting Bits` و `Reverse Bits` را حل کن.

---

## 📅 روز ۷: مرور + پروژه

### 🎯 کارهای امروز

1. **مرور JVM**: Heap, Stack, Metaspace, GC
2. **مرور Profiling**: `jcmd`, `jmap`, `jstack`, JFR
3. **مرور DP**: 1D, 2D, Knapsack, LCS, LIS
4. **مرور Bit Manipulation**: XOR, bit tricks
5. **بازنویسی DSA**:
    - Coin Change
    - Partition Equal Subset Sum
    - Edit Distance
6. **Mock Interview**: با تایمر ۴۵ دقیقه، `Word Break` را با DP حل کن.
7. **پروژه‌ی هفته: JVM Health Monitor**

### 🎁 پروژه‌ی هفته: JVM Health Monitor

یک برنامه که با `jcmd` و JFR، سلامت JVM را مانیتور می‌کند.

```java
import java.io.*;
import java.lang.management.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

public class JvmHealthMonitor {
    
    private final List<Snapshot> history = new ArrayList<>();
    
    public record Snapshot(
        LocalDateTime time,
        long heapUsed,
        long heapMax,
        long nonHeapUsed,
        int threadCount,
        long gcCount,
        long gcTimeMs,
        double cpuLoad
    ) {}
    
    public Snapshot capture() {
        var mem = ManagementFactory.getMemoryMXBean();
        var heap = mem.getHeapMemoryUsage();
        var nonHeap = mem.getNonHeapMemoryUsage();
        var threads = ManagementFactory.getThreadMXBean();
        var gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        var os = ManagementFactory.getOperatingSystemMXBean();
        
        long gcCount = 0, gcTime = 0;
        for (var gc : gcBeans) {
            gcCount += gc.getCollectionCount();
            gcTime += gc.getCollectionTime();
        }
        
        var cpuLoad = -1.0;
        if (os instanceof com.sun.management.OperatingSystemMXBean sunOs) {
            cpuLoad = sunOs.getProcessCpuLoad() * 100;
        }
        
        var snapshot = new Snapshot(
            LocalDateTime.now(),
            heap.getUsed() / 1024 / 1024,
            heap.getMax() / 1024 / 1024,
            nonHeap.getUsed() / 1024 / 1024,
            threads.getThreadCount(),
            gcCount,
            gcTime,
            cpuLoad
        );
        history.add(snapshot);
        return snapshot;
    }
    
    public void printReport() {
        System.out.println("=== JVM Health Report ===");
        System.out.printf("%-20s %10s %10s %10s %10s %10s%n",
            "Time", "Heap(MB)", "Max(MB)", "Threads", "GC Count", "GC(ms)");
        
        for (var s : history) {
            System.out.printf("%-20s %10d %10d %10d %10d %10d%n",
                s.time().toLocalTime(),
                s.heapUsed(), s.heapMax(),
                s.threadCount(), s.gcCount(), s.gcTimeMs());
        }
    }
    
    public void detectLeaks() {
        if (history.size() < 3) return;
        var first = history.get(0);
        var last = history.get(history.size() - 1);
        
        var heapGrowth = last.heapUsed() - first.heapUsed();
        var minutes = java.time.Duration.between(first.time(), last.time()).toMinutes();
        
        if (minutes > 0 && heapGrowth > 50) {
            System.out.printf("⚠️ Heap رشد %d MB در %d دقیقه — احتمال leak%n",
                heapGrowth, minutes);
        } else {
            System.out.println("✅ Heap پایدار است");
        }
    }
    
    public void run(int intervalSeconds, int durationSeconds) 
            throws InterruptedException {
        var end = System.currentTimeMillis() + durationSeconds * 1000L;
        
        while (System.currentTimeMillis() < end) {
            var s = capture();
            System.out.printf("[%s] Heap: %d/%d MB, Threads: %d, GC: %d%n",
                s.time().toLocalTime(), s.heapUsed(), s.heapMax(),
                s.threadCount(), s.gcCount());
            Thread.sleep(intervalSeconds * 1000L);
        }
        
        printReport();
        detectLeaks();
    }
    
    public static void main(String[] args) throws Exception {
        var monitor = new JvmHealthMonitor();
        
        // شبیه‌سازی بار
        var executor = Executors.newFixedThreadPool(4);
        for (var i = 0; i < 4; i++) {
            executor.submit(() -> {
                var list = new ArrayList<byte[]>();
                while (true) {
                    list.add(new byte[1024 * 100]); // 100KB
                    if (list.size() > 1000) list.clear();
                    try { Thread.sleep(10); } catch (InterruptedException e) { return; }
                }
            });
        }
        
        monitor.run(2, 20); // هر ۲ ثانیه، برای ۲۰ ثانیه
        executor.shutdownNow();
    }
}
```

**توسعه‌ی اختیاری:**
- JFR recording و تحلیل خودکار
- `jcmd <pid> GC.heap_info` را از `ProcessBuilder` صدا بزن
- هشدار در صورت GC pause طولانی
- ذخیره در CSV و رسم نمودار
- Metric export به Prometheus
- مقایسه با baseline

**نکته:** این پروژه به تو نشان می‌دهد چطور در production، JVM را مانیتور کنی. این مهارت در مصاحبه‌های Senior خیلی ارزشمند است.

### 📝 چک‌لیست پایان هفته

- [ ] ساختار JVM را می‌شناسم (Heap, Stack, Metaspace)
- [ ] تفاوت GCها را می‌دانم (Serial, Parallel, G1, ZGC)
- [ ] با `jcmd`, `jmap`, `jstack` کار کرده‌ام
- [ ] JFR را اجرا و تحلیل کرده‌ام
- [ ] 1D DP را پیاده کرده‌ام (Climbing Stairs, House Robber)
- [ ] 2D DP را پیاده کرده‌ام (LCS, Edit Distance)
- [ ] Knapsack (0/1 و Unbounded) را می‌دانم
- [ ] Bit Manipulation tricks را بلدم
- [ ] ۷ مسئله‌ی DSA را حل کرده‌ام
- [ ] پروژه‌ی JVM Health Monitor را کامل کرده‌ام
- [ ] Mock Interview انجام داده‌ام

---

## 📊 آمار پایان هفته ۷

| مورد | تعداد |
|---|---|
| ویژگی‌های Java 17 | ۴ (JVM, GC, Profiling, Migration) |
| الگوهای DP | ۵ (1D, 2D, Knapsack, LCS, LIS) |
| Bit Tricks | ۱۳ |
| مسائل DSA | ۷ |
| پروژه | ۱ |
| Mock Interview | ۱ |
| **مجموع مسائل تا الان** | **۴۹** |
| **مجموع ویژگی‌ها تا الان** | **۲۸** |

---

## 💡 نکات مهم برای هفته ۸ (آخر)

هفته‌ی آخر، **مرور و Mock Interview** است:
- مرور تمام مفاهیم (Records, Sealed, Pattern Matching, Stream, GC, DP)
- ۷ Mock Interview کامل (یکی هر روز)
- پروژه‌ی نهایی: **LRU Cache + Rate Limiter**
- پورتفولیو و آماده‌سازی برای مصاحبه

اگر خواستی، می‌توانم:
- **هفته‌ی هشتم** را با همین سطح جزئیات بنویسم
- یک **پروژه‌ی Maven کامل** با تمام کدهای هفت هفته بسازم
- یک **آزمون خودارزیابی جامع** برای مرور کل مسیر طراحی کنم
- یک **راهنمای آماده‌سازی مصاحبه** (Behavioral + Technical) بنویسم

کدام را اول شروع کنیم؟

</div>



<!-- SOURCE: week8.md -->
# File: week8.md

# File: /pragraming/javaCore/java17/doc/week8.md

عالی! هفته‌ی هشتم آخرین هفته است و روی **مرور جامع**، **Mock Interview**، و **پروژه‌ی نهایی** تمرکز دارد. این هفته، هفته‌ی تثبیت است — نه یادگیری چیز جدید، بلکه تبدیل دانش به مهارت.

---

## 📅 هفته ۸ — ساختار کلی

هر روز شامل سه بخش است:
- **مرور (۳۰ دقیقه):** مرور یک حوزه‌ی Java 17 یا DSA
- **Mock Interview (۶۰ دقیقه):** یک مسئله با تایمر، به‌صورت واقعی
- **بازتاب (۱۵ دقیقه):** نوشتن نقاط قوت و ضعف

**نکته‌ی مهم:** در این هفته، از IDE استفاده‌ی خودکار (autocomplete) را کم کن. در مصاحبه‌های واقعی معمولاً باید کد را تایپ کنی. پس با یک ادیتور ساده یا کاغذ تمرین کن.

---

## 📅 روز ۱: مرور Java 17 — زبان

### 🎓 بخش مرور (۳۰ دقیقه)

**چک‌لیست درونی:** بدون نگاه کردن به منابع، این سؤالات را جواب بده:

**۱. `var`**
- کجا مجاز است؟ کجا نه؟
- آیا داینامیک تایپینگ است؟
- تفاوت با `Object` چیست؟

**۲. Records**
- چه چیزی خودکار ساخته می‌شود؟
- Compact constructor چیست؟
- آیا می‌تواند `extends` کند؟
- آیا می‌تواند mutable باشد؟

**۳. Sealed**
- سه حالت زیرکلاس چیست؟
- چرا با Record ترکیب می‌شود؟
- محدودیت ماژول/پکیج چیست؟

**۴. Pattern Matching**
- `instanceof` pattern چه مشکلی را حل می‌کند؟
- تفاوت `switch` expression و `switch` statement؟
- Guarded pattern چیست؟
- Record deconstruction pattern چیست؟

**۵. Text Blocks**
- قوانین incidental whitespace چیست؟
- `\s` و `\` چه کاری می‌کنند؟

**۶. Stream**
- تفاوت intermediate و terminal operation؟
- `map` vs `flatMap`؟
- `Stream` یک‌بار مصرف است؟
- `parallelStream` کجا مفید است؟

**۷. Optional**
- چه وقت استفاده کنیم؟ چه وقت نه؟
- `orElse` vs `orElseGet`؟
- چرا نباید field باشد؟

**پاسخ‌ها را روی کاغذ بنویس.** بعد با منابع چک کن.

### 🎤 Mock Interview ۱ (۶۰ دقیقه)

**مسئله:** LRU Cache (LeetCode 146)

```
یک LRU (Least Recently Used) Cache طراحی کن که 
get(key) و put(key, value) را در O(1) انجام دهد.
ظرفیت مشخص است.
```

**قوانین Mock:**
- تایمر ۴۵ دقیقه
- اول سؤال را تکرار کن و edge caseها را بپرس
- رویکرد را قبل از کد توضیح بده
- کد را با ادیتور ساده بنویس (نه autocomplete)
- تست دستی روی چند مثال

**راه‌حل:** HashMap + DoublyLinkedList. (در ادامه‌ی پروژه می‌بینی)

### 📝 بازتاب
- کدام ویژگی Java 17 را راحت جواب دادی؟
- کدام یکی سخت بود؟ چرا؟
- در Mock Interview چقدر وقت صرف کردی؟ کجا گیر کردی؟

---

## 📅 روز ۲: مرور DSA — آرایه، رشته، HashMap

### 🎓 بخش مرور (۳۰ دقیقه)

**الگوهای کلیدی این حوزه:**
1. **Two Pointers** — آرایه/رشته مرتب، جستجوی جفت
2. **Sliding Window** — زیرآرایه/زیررشته با شرط
3. **HashMap/HashSet** — شمارش، جستجو، frequency
4. **Prefix Sum** — مجموع زیرآرایه
5. **Kadane** — حداکثر زیرآرایه

**سؤالات مرور:**
- تفاوت Two Pointers و Sliding Window؟
- چه وقت از HashMap به‌جای Sort استفاده کنیم؟
- Prefix Sum چه مشکلی را حل می‌کند؟

**تمرین سریع روی کاغذ:**
- Two Sum را در ۳ دقیقه بنویس
- Longest Substring را در ۵ دقیقه بنویس

### 🎤 Mock Interview ۲ (۶۰ دقیقه)

**مسئله:** Minimum Window Substring (LeetCode 76)

```
دو رشته s و t. کوچک‌ترین زیررشته‌ی s که همه‌ی 
کاراکترهای t را (با فرکانس) داشته باشد را پیدا کن.
```

**راه‌حل:** Sliding Window با frequency map.

**نکات مصاحبه:**
- چرا Sliding Window کار می‌کند؟
- چرا می‌توان پنجره را بزرگ کرد وقتی شرط برقرار نیست؟
- چرا می‌توان کوچک کرد وقتی شرط برقرار است؟

### 📝 بازتاب
- آیا در ۴۵ دقیقه تمام شد؟
- آیا edge caseها را پرسیدی؟
- آیا راه‌حل بهینه را پیدا کردی؟

---

## 📅 روز ۳: مرور DSA — درخت، Heap، Trie

### 🎓 بخش مرور (۳۰ دقیقه)

**الگوهای کلیدی:**
1. **DFS (Recursive)** — پیمایش‌های درخت
2. **BFS (Queue)** — Level-order
3. **BST Properties** — Inorder صعودی، جستجو
4. **Heap** — Kth، Top K، Merge K
5. **Trie** — Prefix search

**سؤالات مرور:**
- Inorder/Preorder/Postorder چه تفاوتی دارند؟
- Morris Traversal چرا O(1) فضا است؟
- Heap vs TreeMap چه وقت؟
- Trie چه وقتی از HashMap بهتر است؟

**تمرین روی کاغذ:**
- `maxDepth` را بنویس (recursive + iterative)
- `levelOrder` را بنویس
- `validateBST` را بنویس

### 🎤 Mock Interview ۳ (۶۰ دقیقه)

**مسئله:** Serialize and Deserialize Binary Tree (LeetCode 297)

```
یک درخت دودویی را به رشته تبدیل کن و برگردان.
```

**راه‌حل:** Preorder با `null` marker. یا BFS.

**نکات:**
- چرا Preorder + null کافی است؟
- چرا Inorder تنها کافی نیست؟
- آیا می‌توان بدون null marker؟ (بله با تعداد)

### 📝 بازتاب
- آیا با `StringBuilder` کد را بهینه کردی؟
- آیا از `Arrays.stream` برای split استفاده کردی؟
- edge case: درخت خالی، یک گره، چپ‌گرا، راست‌گرا

---

## 📅 روز ۴: مرور DSA — گراف، Union-Find، Dijkstra

### 🎓 بخش مرور (۳۰ دقیقه)

**الگوهای کلیدی:**
1. **BFS/DFS روی Grid** — Number of Islands
2. **Topological Sort** — Course Schedule
3. **Union-Find** — Components, Cycle
4. **Dijkstra** — Shortest Path
5. **Bellman-Ford** — Negative weights

**سؤالات مرور:**
- BFS vs DFS — چه وقت؟
- Topological Sort روی گراف با cycle چه می‌شود؟
- Dijkstra چرا روی وزن منفی کار نمی‌کند؟
- Union-Find با Path Compression چقدر سریع است؟

**تمرین روی کاغذ:**
- Union-Find را از حفظ بنویس
- BFS با distance بنویس

### 🎤 Mock Interview ۴ (۶۰ دقیقه)

**مسئله:** Alien Dictionary (LeetCode 269)

```
لیستی از کلمات مرتب‌شده بر اساس الفبای بیگانه.
ترتیب حروف الفبا را پیدا کن.
```

**راه‌حل:** Topological Sort روی گراف حروف.

**نکات:**
- چگونه یال‌ها را استخراج می‌کنی؟
- چرا باید cycle را چک کنی؟
- edge case: ترتیب نامعتبر (مثل `["abc", "ab"]`)

### 📝 بازتاب
- آیا edge case `["abc", "ab"]` را ديدي؟
- آیا cycle detection را درست انجام دادی؟

---

## 📅 روز ۵: مرور DSA — DP و Bit Manipulation

### 🎓 بخش مرور (۳۰ دقیقه)

**الگوهای کلیدی:**
1. **1D DP** — Fibonacci, House Robber
2. **2D DP** — LCS, Edit Distance
3. **Knapsack** — 0/1, Unbounded
4. **LIS** — O(n²) و O(n log n)
5. **Bit Tricks** — XOR, mask, count

**سؤالات مرور:**
- سه رویکرد DP: recursive, memoization, tabulation؟
- تفاوت 0/1 و Unbounded Knapsack؟
- چرا در 0/1 Knapsack از بالا به پایین iterate می‌کنیم؟
- XOR سه ویژگی مهم؟

**تمرین روی کاغذ:**
- Coin Change بنویس
- LCS بنویس
- Single Number بنویس

### 🎤 Mock Interview ۵ (۶۰ دقیقه)

**مسئله:** Word Break (LeetCode 139)

```
رشته s و dictionary. آیا می‌توان s را به کلمات dictionary تقسیم کرد؟
```

**راه‌حل:**
```java
public boolean wordBreak(String s, List<String> wordDict) {
    var dict = new HashSet<>(wordDict);
    var n = s.length();
    var dp = new boolean[n + 1];
    dp[0] = true;
    
    for (var i = 1; i <= n; i++) {
        for (var j = 0; j < i; j++) {
            if (dp[j] && dict.contains(s.substring(j, i))) {
                dp[i] = true;
                break;
            }
        }
    }
    return dp[n];
}
```

**نکات:**
- چرا `dp[0] = true`؟
- چرا `break` می‌زنیم؟
- پیچیدگی: O(n² × m) زمان، O(n) فضا

### 📝 بازتاب
- آیا در ۴۵ دقیقه تمام شد؟
- آیا از `HashSet` برای dictionary استفاده کردی؟
- آیا substring را بهینه کردی؟

---

## 📅 روز ۶: مرور Java 17 — پلتفرم و JVM

### 🎓 بخش مرور (۳۰ دقیقه)

**سؤالات کلیدی:**

**۱. GC:**
- چرا G1 پیش‌فرض شد؟
- تفاوت G1 و ZGC؟
- `MaxGCPauseMillis` چه می‌کند؟

**۲. JVM Memory:**
- تفاوت Heap و Stack؟
- Metaspace کجاست؟
- PermGen چه شد؟

**۳. Profiling:**
- `jcmd`, `jmap`, `jstack` برای چه؟
- JFR چیست؟
- چطور memory leak پیدا می‌کنی؟

**۴. Migration:**
- چالش‌های 8 → 17؟
- `javax` → `jakarta`؟
- `--add-opens`؟

**۵. Modules:**
- `module-info.java` چه چیزی دارد؟
- `requires transitive`؟
- `exports ... to`؟

**پاسخ‌ها را روی کاغذ بنویس.**

### 🎤 Mock Interview ۶ (۶۰ دقیقه)

**مسئله‌ی Design:** Rate Limiter

```
یک Rate Limiter طراحی کن که در یک پنجره‌ی زمانی، 
حداکثر N درخواست را قبول کند. Thread-safe باشد.
```

**راه‌حل ۱ — Fixed Window:**
```java
public class FixedWindowRateLimiter {
    private final int maxRequests;
    private final long windowMs;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    
    private static class Window {
        long startTime;
        AtomicInteger count = new AtomicInteger(0);
    }
    
    public FixedWindowRateLimiter(int maxRequests, long windowMs) {
        this.maxRequests = maxRequests;
        this.windowMs = windowMs;
    }
    
    public boolean allow(String key) {
        var now = System.currentTimeMillis();
        var window = windows.computeIfAbsent(key, k -> {
            var w = new Window();
            w.startTime = now;
            return w;
        });
        
        synchronized (window) {
            if (now - window.startTime >= windowMs) {
                window.startTime = now;
                window.count.set(0);
            }
            return window.count.incrementAndGet() <= maxRequests;
        }
    }
}
```

**راه‌حل ۲ — Sliding Window Log:**
```java
public class SlidingWindowRateLimiter {
    private final int maxRequests;
    private final long windowMs;
    private final Map<String, Deque<Long>> logs = new ConcurrentHashMap<>();
    
    public SlidingWindowRateLimiter(int maxRequests, long windowMs) {
        this.maxRequests = maxRequests;
        this.windowMs = windowMs;
    }
    
    public synchronized boolean allow(String key) {
        var now = System.currentTimeMillis();
        var log = logs.computeIfAbsent(key, k -> new ArrayDeque<>());
        
        while (!log.isEmpty() && now - log.peekFirst() >= windowMs) {
            log.pollFirst();
        }
        
        if (log.size() < maxRequests) {
            log.offerLast(now);
            return true;
        }
        return false;
    }
}
```

**نکات:**
- Fixed Window ساده‌تر، ولی burst در مرز پنجره دارد.
- Sliding Window دقیق‌تر، ولی حافظه بیشتر.
- Token Bucket و Leaky Bucket هم هست.

### 📝 بازتاب
- آیا thread-safety را رعایت کردی؟
- آیا `ConcurrentHashMap` را انتخاب کردی؟
- آیا می‌توانی الگوریتم‌های مختلف را مقایسه کنی؟

---

## 📅 روز ۷: Mock Interview نهایی + پروژه‌ی نهایی

### 🎓 صبح: Mock Interview ۷ (۶۰ دقیقه)

**مسئله:** LRU Cache — نسخه‌ی نهایی

```
LRU Cache با ظرفیت مشخص. get و put در O(1).
```

**راه‌حل نهایی:**
```java
public class LRUCache<K, V> {
    
    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> prev, next;
        Node(K key, V value) { this.key = key; this.value = value; }
    }
    
    private final int capacity;
    private final Map<K, Node<K, V>> map = new HashMap<>();
    private final Node<K, V> head = new Node<>(null, null);
    private final Node<K, V> tail = new Node<>(null, null);
    
    public LRUCache(int capacity) {
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }
    
    public V get(K key) {
        var node = map.get(key);
        if (node == null) return null;
        moveToFront(node);
        return node.value;
    }
    
    public void put(K key, V value) {
        var node = map.get(key);
        if (node != null) {
            node.value = value;
            moveToFront(node);
            return;
        }
        
        if (map.size() == capacity) {
            var lru = tail.prev;
            remove(lru);
            map.remove(lru.key);
        }
        
        var newNode = new Node<>(key, value);
        addFirst(newNode);
        map.put(key, newNode);
    }
    
    private void moveToFront(Node<K, V> node) {
        remove(node);
        addFirst(node);
    }
    
    private void remove(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }
    
    private void addFirst(Node<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }
}
```

**نکات مهم:**
- چرا `HashMap` + `DoublyLinkedList`؟
- چرا از `LinkedHashMap` استفاده نکردم؟
- چرا `Node` را `static` کردم؟

### 🎁 پروژه‌ی نهایی: Mini Cache Library

یک کتابخانه‌ی کوچک با چند نوع Cache:

```java
public interface Cache<K, V> {
    V get(K key);
    void put(K key, V value);
    int size();
    void clear();
}

// پیاده‌سازی‌ها
public class LruCache<K, V> implements Cache<K, V> { /* ... */ }
public class TtlCache<K, V> implements Cache<K, V> { /* ... */ }
public class LfuCache<K, V> implements Cache<K, V> { /* ... */ }

// Builder با Java 17 idiom
public class CacheBuilder<K, V> {
    private int capacity = 100;
    private Duration ttl;
    private Policy policy = Policy.LRU;
    
    public enum Policy { LRU, LFU, TTL }
    
    public CacheBuilder<K, V> capacity(int c) { this.capacity = c; return this; }
    public CacheBuilder<K, V> ttl(Duration d) { this.ttl = d; return this; }
    public CacheBuilder<K, V> policy(Policy p) { this.policy = p; return this; }
    
    public Cache<K, V> build() {
        return switch (policy) {
            case LRU -> new LruCache<>(capacity);
            case LFU -> new LfuCache<>(capacity);
            case TTL -> new TtlCache<>(capacity, ttl);
        };
    }
}
```

**توسعه‌ی اختیاری:**
- Thread-safe wrapper
- Statistics (hit/miss rate)
- Loading cache (با `Function<K, V>`)
- Eviction listener
- Metrics export

### 📝 بازتاب نهایی — پایان ۸ هفته

**سؤالات:**
1. کدام هفته سخت‌ترین بود؟ چرا؟
2. کدام ویژگی Java 17 بیشترین تأثیر را روی کد روزمره‌ات دارد؟
3. کدام الگوی DSA را هنوز راحت نیستی؟
4. چه چیزی را باید بعد از این ۸ هفته ادامه بدهی؟
5. آیا آماده‌ی مصاحبه هستی؟ چه چیزی کم داری؟

**یک فایل `reflection.md` بنویس با پاسخ به این سؤالات.**

---

## 📊 آمار کل ۸ هفته

| مورد | تعداد |
|---|---|
| ویژگی‌های Java 17 | ۲۸+ |
| الگوهای DSA | ۲۰+ |
| ساختارهای داده | ۱۰+ |
| مسائل DSA | ۵۰+ |
| Mock Interview | ۸ |
| پروژه | ۸ |
| فایل‌های Markdown | ۵۶+ |

---

## 🎯 برنامه‌ی بعد از ۸ هفته

**اگر آماده‌ی مصاحبه هستی:**
- **LeetCode Contest** هفتگی برای سرعت
- **Mock Interview** با دوستان یا Pramp/Interviewing.io
- **System Design** برای سطوح بالاتر
- **Behavioral** مصاحبه (STAR method)
- **CV و پورتفولیو** روی GitHub

**اگر می‌خواهی عمیق‌تر شوی:**
- **Concurrency** عمیق‌تر (JMM, locks, atomics)
- **JVM Internals** (JIT, bytecode, class loading)
- **Spring Framework 6** و Java 17 idioms
- **Reactive** (Project Reactor, RxJava)
- **Kotlin** (اگر می‌خواهی از Java مهاجرت کنی)

**اگر می‌خواهی تدریس کنی:**
- یک **بلاگ** بنویس
- یک **ویدیو** بساز
- یک **دوره** طراحی کن
- **متن‌باز** (open source) مشارکت کن

---

## 🏆 نکته‌ی پایانی

بعد از ۸ هفته، تو:
- **Java 17** را عمیق می‌شناسی
- **۵۰+ مسئله‌ی DSA** را حل کرده‌ای
- **۸ پروژه** ساخته‌ای
- **۸ Mock Interview** انجام داده‌ای
- یک **پورتفولیوی واقعی** داری

حس "چیزی بلد نیستم" که اول گفتی، الان باید جای خود را به **اطمینان** داده باشد. اما یادت باشد:

> **مهارت با تکرار ساخته می‌شود، نه با خواندن.**

پس بعد از این ۸ هفته، **متوقف نشو**. هر روز ۳۰ دقیقه DSA، هر هفته یک Mock، هر ماه یک پروژه‌ی جدید. این چرخه‌ی رشد است.

---

## 📄 می‌خواهی چه چیزی برایت بسازم؟

الان که ۸ هفته تمام شد، می‌توانم:
1. یک **پروژه‌ی Maven کامل** با تمام کدهای ۸ هفته بسازم
2. یک **بانک ۱۰۰ سؤال مصاحبه** درباره Java 17 + DSA طراحی کنم
3. یک **راهنمای Behavioral Interview** با STAR method بنویسم
4. یک **System Design Primer** برای مصاحبه‌های Senior بسازم
5. **CV و LinkedIn** را برای موقعیت‌های Java 17 بهینه کنیم

کدام را اول شروع کنیم؟

</div>



<!-- SOURCE: 1.md -->
# File: 1.md

# File: /pragraming/javaCore/java8/1.md

Java 8 was a landmark release that fundamentally changed how Java developers write code, introducing functional programming concepts to the language. For a core review, it's essential to understand its most impactful features, which primarily center around **Lambda Expressions, the Stream API, and a suite of new APIs** for modern application development.

### 📝 Lambda Expressions & Functional Interfaces
These are the foundation of Java 8's functional style.

*   **Lambda Expressions**: These allow you to treat functionality as a method argument or code as data. They provide a clear and concise way to represent a single method interface using an expression. The basic syntax is `(parameters) -> expression` or `(parameters) -> { statements; }`.
    ```java
    // Before Java 8: Anonymous inner class
    Runnable r = new Runnable() {
        @Override
        public void run() {
            System.out.println("Hello, Java 8!");
        }
    };

    // With Java 8 Lambda
    Runnable r = () -> System.out.println("Hello, Java 8!");
    ```
*   **Functional Interfaces**: A functional interface is any interface that contains **exactly one abstract method** (it can still have multiple default or static methods). This is the type that a lambda expression targets. The `@FunctionalInterface` annotation is optional but helps the compiler enforce the single-abstract-method rule.
    ```java
    @FunctionalInterface
    interface MathOperation {
        int operate(int a, int b);
    }

    MathOperation addition = (a, b) -> a + b; // Lambda targets the functional interface
    ```
*   **Method References**: A shorthand notation for a lambda expression that simply calls an existing method. It uses the `::` operator and makes code even more readable. There are four main types: static method reference (`Integer::parseInt`), instance method of a particular object (`System.out::println`), instance method of an arbitrary object of a type (`String::toUpperCase`), and constructor reference (`ArrayList::new`).

### 🌊 The Stream API
The Stream API provides a powerful, declarative way to process sequences of elements (like collections) with functional-style operations.

*   **Key Concepts**:
    *   **Declarative**: You specify *what* you want to do, not *how* to do it (unlike traditional loops).
    *   **Lazy Evaluation**: Intermediate operations (like `filter`, `map`) are not executed until a terminal operation (like `collect`, `forEach`) is called.
    *   **Parallel Processing**: Streams can easily leverage multiple cores with `.parallelStream()`.
*   **Common Operations**:
    *   **Intermediate Operations** (return a new Stream): `filter()`, `map()`, `flatMap()`, `distinct()`, `sorted()`, `limit()`, `skip()`.
    *   **Terminal Operations** (produce a result or side-effect): `forEach()`, `collect()`, `reduce()`, `count()`, `anyMatch()`, `findFirst()`.
    ```java
    List<String> names = Arrays.asList("Alice", "Bob", "Charlie", "David");

    // Imperative style (pre-Java 8)
    for (String name : names) {
        if (name.startsWith("A")) {
            System.out.println(name.toUpperCase());
        }
    }

    // Functional style with Stream API
    names.stream()
         .filter(name -> name.startsWith("A"))
         .map(String::toUpperCase)
         .forEach(System.out::println);
    ```

### 🛡️ Optional Class
`Optional<T>` is a container object that may or may not contain a non-null value. Its primary purpose is to provide a **clearer API signal** that a method might return no result, and to help avoid `NullPointerException`.

```java
// Instead of returning null, a method can return an Optional
public Optional<String> findUserById(int id) {
    // ... lookup logic
    return Optional.ofNullable(user); // Wraps a possibly null value
}

// Using the Optional
Optional<String> user = findUserById(123);
String name = user.orElse("Guest"); // Provides a default value if empty
user.ifPresent(System.out::println); // Executes only if a value is present
```

### ⏰ New Date and Time API (`java.time`)
This API was introduced to fix the design flaws of the old `java.util.Date` and `Calendar` classes. It is **immutable and thread-safe**, providing a fluent interface for date-time manipulation.

*   **Core Classes**:
    *   `LocalDate`, `LocalTime`, `LocalDateTime`: Represent date and/or time without a timezone.
    *   `ZonedDateTime`: Represents a date-time with a specific timezone.
    *   `Instant`: Represents a point in time (machine-readable timestamp).
    *   `Duration` and `Period`: Used to represent amounts of time.
    *   `DateTimeFormatter`: For parsing and formatting date-time objects.
    ```java
    LocalDate today = LocalDate.now();
    LocalDate nextWeek = today.plusWeeks(1);
    LocalTime now = LocalTime.of(14, 30);

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    String formattedDate = today.format(formatter);
    ```

### ⚡ Concurrency: CompletableFuture
`CompletableFuture<T>` is a major enhancement for asynchronous programming. It implements both `Future` and `CompletionStage`, allowing you to **compose, combine, and chain asynchronous computations** in a non-blocking way.

```java
// Start an asynchronous task
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    // Simulate a long-running task
    return "Result";
});

// Chain another operation to run when the first completes
future.thenApply(result -> result + " Processed")
      .thenAccept(finalResult -> System.out.println(finalResult));
```

### 🔧 Other Core Enhancements
*   **Default Methods**: Allow interfaces to have method implementations without breaking existing implementing classes. This enables library evolution (e.g., adding `forEach` to `Iterable`).
*   **Static Methods in Interfaces**: Interfaces can now have static helper methods.
*   **Enhanced `Map` API**: New methods like `getOrDefault()`, `forEach()`, `computeIfAbsent()`, `merge()`, and `replaceAll()` make working with maps easier.
*   **Repeating & Type Annotations**: You can apply the same annotation multiple times to a declaration, and annotations can be placed on any type use.
*   **Nashorn JavaScript Engine**: A new, faster JavaScript engine integrated into the JVM, allowing seamless interaction between Java and JavaScript.

### 💎 Summary
For a core review, focus on mastering **Lambdas, Functional Interfaces, and the Stream API**, as they are the most transformative features. Then, ensure you are comfortable using **`Optional`** for null safety and the **`java.time`** API for all date/time operations. Understanding **`CompletableFuture`** is crucial for writing modern, non-blocking asynchronous code. These features together define the modern Java programming paradigm.

If you'd like to dive deeper into any specific area, such as advanced Stream collectors or `CompletableFuture` composition patterns, feel free to ask.



<!-- SOURCE: 2.md -->
# File: 2.md

# File: /pragraming/javaCore/java8/2.md

Great — here’s a deeper Java 8 core review focused on the two areas I mentioned: **advanced Stream collectors** and **CompletableFuture composition patterns**.

---

## 1. Advanced Stream Collectors

`Collectors` is the workhorse of terminal stream operations. Basic `toList()` is common, but Java 8’s collector API supports grouping, partitioning, mapping, reducing, and post-processing.

### 1.1 `toMap` — and duplicate-key handling

```java
Map<Integer, String> idToName = people.stream()
    .collect(Collectors.toMap(
        Person::getId,
        Person::getName
    ));
```

If two elements produce the same key, `toMap` throws `IllegalStateException`. Provide a merge function:

```java
Map<Integer, String> idToName = people.stream()
    .collect(Collectors.toMap(
        Person::getId,
        Person::getName,
        (existing, replacement) -> existing // keep first
    ));
```

You can also specify the map supplier:

```java
Map<Integer, String> idToName = people.stream()
    .collect(Collectors.toMap(
        Person::getId,
        Person::getName,
        (a, b) -> a,
        LinkedHashMap::new
    ));
```

### 1.2 `groupingBy` with downstream collectors

`groupingBy` becomes powerful when you add a downstream collector.

```java
// Group people by department, then collect names
Map<String, List<String>> namesByDept = people.stream()
    .collect(Collectors.groupingBy(
        Person::getDepartment,
        Collectors.mapping(Person::getName, Collectors.toList())
    ));
```

```java
// Count people per department
Map<String, Long> countByDept = people.stream()
    .collect(Collectors.groupingBy(
        Person::getDepartment,
        Collectors.counting()
    ));
```

```java
// Average salary per department
Map<String, Double> avgSalaryByDept = people.stream()
    .collect(Collectors.groupingBy(
        Person::getDepartment,
        Collectors.averagingDouble(Person::getSalary)
    ));
```

```java
// Sum salaries per department
Map<String, Integer> totalSalaryByDept = people.stream()
    .collect(Collectors.groupingBy(
        Person::getDepartment,
        Collectors.summingInt(Person::getSalary)
    ));
```

```java
// Group by department, then by role
Map<String, Map<String, List<Person>>> byDeptThenRole = people.stream()
    .collect(Collectors.groupingBy(
        Person::getDepartment,
        Collectors.groupingBy(Person::getRole)
    ));
```

### 1.3 `partitioningBy`

`partitioningBy` always returns a `Map<Boolean, ...>` with both `true` and `false` keys.

```java
Map<Boolean, List<Person>> partitioned = people.stream()
    .collect(Collectors.partitioningBy(p -> p.getSalary() > 100_000));

List<Person> highEarners = partitioned.get(true);
List<Person> others = partitioned.get(false);
```

With downstream collector:

```java
Map<Boolean, Long> counts = people.stream()
    .collect(Collectors.partitioningBy(
        p -> p.getSalary() > 100_000,
        Collectors.counting()
    ));
```

### 1.4 `joining`

```java
String names = people.stream()
    .map(Person::getName)
    .collect(Collectors.joining(", ", "[", "]"));
// [Alice, Bob, Charlie]
```

### 1.5 `collectingAndThen`

Use `collectingAndThen` to post-process the collector result.

```java
List<String> immutableNames = people.stream()
    .map(Person::getName)
    .collect(Collectors.collectingAndThen(
        Collectors.toList(),
        Collections::unmodifiableList
    ));
```

### 1.6 `summarizingInt` / `summarizingDouble`

```java
IntSummaryStatistics stats = people.stream()
    .collect(Collectors.summarizingInt(Person::getAge));

System.out.println(stats.getCount());
System.out.println(stats.getMin());
System.out.println(stats.getMax());
System.out.println(stats.getAverage());
System.out.println(stats.getSum());
```

### 1.7 Custom collector — when built-ins are not enough

A `Collector<T, A, R>` has:
- **supplier** — creates the mutable accumulator
- **accumulator** — adds one element
- **combiner** — merges two accumulators for parallel streams
- **finisher** — transforms accumulator into final result
- **characteristics** — e.g. `CONCURRENT`, `UNORDERED`

Example: collect to an immutable `Set` without `collectingAndThen`:

```java
Collector<String, ?, Set<String>> toImmutableSet =
    Collector.of(
        HashSet::new,
        Set::add,
        (left, right) -> { left.addAll(right); return left; },
        Collections::unmodifiableSet
    );
```

### 1.8 Common Stream/Collector pitfalls

- **Streams are single-use**: a stream cannot be reused after a terminal operation.
- **Avoid side effects in `map`/`filter`**; prefer pure functions.
- **Parallel streams are not automatically faster**; they help for CPU-bound, splittable, stateless workloads. Avoid for I/O and small collections.
- **`groupingBy` does not preserve encounter order by default** unless you use `LinkedHashMap::new` as the map supplier.
- **`toMap` needs a merge function** when duplicate keys are possible.
- **`null` values in streams** can cause `NullPointerException` in collectors like `toMap`; filter or wrap with `Optional`.

---

## 2. CompletableFuture Composition Patterns

`CompletableFuture<T>` implements `Future<T>` and `CompletionStage<T>`. It supports non-blocking composition of asynchronous tasks.

### 2.1 Creating async tasks

```java
CompletableFuture<String> supply = CompletableFuture.supplyAsync(() -> "value");
CompletableFuture<Void> run = CompletableFuture.runAsync(() -> System.out.println("task"));
```

By default, async methods use `ForkJoinPool.commonPool()`. For blocking I/O, pass a dedicated executor:

```java
ExecutorService executor = Executors.newFixedThreadPool(10);

CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    // blocking call
    return callRemoteService();
}, executor);
```

### 2.2 `thenApply` vs `thenCompose`

- **`thenApply`** transforms the result: `T -> U`
- **`thenCompose`** flattens a future-returning function: `T -> CompletableFuture<U>`

```java
CompletableFuture<String> nameFuture = CompletableFuture.supplyAsync(() -> "alice");

CompletableFuture<Integer> lengthFuture = nameFuture
    .thenApply(String::length); // String -> Integer
```

```java
CompletableFuture<User> userFuture = CompletableFuture.supplyAsync(() -> findUserId("alice"))
    .thenCompose(id -> loadUserAsync(id)); // avoids CompletableFuture<CompletableFuture<User>>
```

If you used `thenApply` with a future-returning function, you would get `CompletableFuture<CompletableFuture<User>>`.

### 2.3 `thenCombine` — combine two independent futures

```java
CompletableFuture<String> firstName = CompletableFuture.supplyAsync(() -> "Alice");
CompletableFuture<String> lastName = CompletableFuture.supplyAsync(() -> "Smith");

CompletableFuture<String> fullName = firstName.thenCombine(
    lastName,
    (first, last) -> first + " " + last
);
```

### 2.4 `allOf` and `anyOf`

`allOf` waits for all futures:

```java
CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> "A");
CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> "B");
CompletableFuture<String> f3 = CompletableFuture.supplyAsync(() -> "C");

CompletableFuture<Void> all = CompletableFuture.allOf(f1, f2, f3);

CompletableFuture<List<String>> results = all.thenApply(v ->
    Stream.of(f1, f2, f3)
        .map(CompletableFuture::join)
        .collect(Collectors.toList())
);
```

`anyOf` completes when any future completes:

```java
CompletableFuture<Object> any = CompletableFuture.anyOf(f1, f2, f3);
```

Note: `allOf` returns `CompletableFuture<Void>`, so you must join the individual futures to get results.

### 2.5 Exception handling

Three common patterns:

```java
// 1. exceptionally: recover with a fallback value
CompletableFuture<String> recovered = future.exceptionally(ex -> "fallback");

// 2. handle: transform result or exception
CompletableFuture<String> handled = future.handle((result, ex) -> {
    if (ex != null) return "error: " + ex.getMessage();
    return result;
});

// 3. whenComplete: observe result/exception without changing it
CompletableFuture<String> observed = future.whenComplete((result, ex) -> {
    if (ex != null) log.error("failed", ex);
    else log.info("result={}", result);
});
```

`handle` can change the result type; `whenComplete` preserves the original result or exception.

### 2.6 Async variants and thread execution

Methods ending in `Async` run the continuation on a thread pool:

```java
future.thenApplyAsync(fn);          // common pool
future.thenApplyAsync(fn, executor); // custom executor
```

Without `Async`, the continuation may run on the thread that completed the previous stage, or the calling thread. For predictable behavior, use the `Async` variants with an explicit executor.

### 2.7 Practical composition pipeline

```java
ExecutorService executor = Executors.newFixedThreadPool(8);

CompletableFuture<OrderSummary> pipeline =
    CompletableFuture.supplyAsync(() -> loadOrder(orderId), executor)
        .thenCompose(order -> CompletableFuture.supplyAsync(
            () -> loadCustomer(order.getCustomerId()), executor))
        .thenCombine(
            CompletableFuture.supplyAsync(() -> loadInventory(orderId), executor),
            (customer, inventory) -> new OrderSummary(customer, inventory)
        )
        .exceptionally(ex -> {
            log.error("order pipeline failed", ex);
            return OrderSummary.empty();
        })
        .whenComplete((summary, ex) -> executor.shutdown());
```

### 2.8 Common `CompletableFuture` pitfalls

- **Blocking on `join()`/`get()` defeats async composition**; compose instead.
- **Do not use the common pool for blocking I/O**; pass a dedicated executor.
- **`thenApply` vs `thenCompose`**: use `thenCompose` when the function returns a `CompletableFuture`.
- **`allOf` does not propagate individual results**; join each future.
- **Exception handling is per-stage**; an exception skips subsequent non-exception-handling stages until `exceptionally`/`handle`.
- **Java 8 lacks `orTimeout` and `completeOnTimeout`** — those arrived in Java 9.

---

### Quick review checklist

- Can you write `groupingBy` with a downstream `mapping`/`counting`/`averaging` collector?
- Can you explain `thenApply` vs `thenCompose` vs `thenCombine`?
- Can you recover from a failed future with `exceptionally` and `handle`?
- Do you know when to pass a custom `Executor` to `supplyAsync`?
- Can you collect parallel stream results with `allOf` and `join`?

If you want, I can turn this into a set of practice questions or a compact cheat sheet.



<!-- SOURCE: 3.md -->
# File: 3.md

# File: /pragraming/javaCore/java8/3.md

# Java 8 Core — Complete Step-by-Step Review

I'll walk through Java 8 from the ground up, in a logical learning order. Each step builds on the previous one.

---

## STEP 1 — Why Java 8 Exists (Context)

Java 8 (released March 2014) was the biggest change to Java since generics. Its goals:

- Bring **functional programming** to Java (lambdas, streams)
- Enable **parallelism** with simple APIs
- Fix the broken **date/time** API
- Improve **null safety**
- Improve **asynchronous** programming

Everything below is a consequence of these goals.

---

## STEP 2 — Lambda Expressions

### 2.1 The problem lambdas solve

Before Java 8, passing behavior required anonymous inner classes — verbose and noisy.

```java
// Pre-Java 8
Comparator<String> c = new Comparator<String>() {
    @Override
    public int compare(String a, String b) {
        return a.length() - b.length();
    }
};
```

### 2.2 Lambda syntax

```java
Comparator<String> c = (a, b) -> a.length() - b.length();
```

Three parts:

| Part | Example |
|------|---------|
| Parameter list | `(a, b)` |
| Arrow | `->` |
| Body (expression or block) | `a.length() - b.length()` or `{ return ...; }` |

### 2.3 Syntax variations

```java
() -> 42                              // no params
x -> x * 2                            // one param, no parens
(x) -> x * 2                          // one param with parens
(x, y) -> x + y                       // two params
(int x, int y) -> x + y               // explicit types
(x, y) -> { return x + y; }           // block body
```

### 2.4 What lambdas can capture

Lambdas can capture **effectively final** local variables (never reassigned).

```java
int base = 10;                        // effectively final
Function<Integer, Integer> f = x -> x + base; // OK

int counter = 0;
counter++;                            // now NOT effectively final
// Function<Integer,Integer> g = x -> x + counter; // compile error
```

They can also use `this` (refers to enclosing instance) — unlike anonymous classes.

---

## STEP 3 — Functional Interfaces

### 3.1 Definition

An interface with **exactly one abstract method** (SAM). Default/static methods don't count.

```java
@FunctionalInterface
interface Calculator {
    int apply(int a, int b);          // single abstract method
}
```

`@FunctionalInterface` is optional but enforces the rule at compile time.

### 3.2 Built-in functional interfaces (`java.util.function`)

| Interface | Method | Signature |
|-----------|--------|-----------|
| `Function<T,R>` | `apply` | `T -> R` |
| `BiFunction<T,U,R>` | `apply` | `(T,U) -> R` |
| `Consumer<T>` | `accept` | `T -> void` |
| `BiConsumer<T,U>` | `accept` | `(T,U) -> void` |
| `Supplier<T>` | `get` | `() -> T` |
| `Predicate<T>` | `test` | `T -> boolean` |
| `BiPredicate<T,U>` | `test` | `(T,U) -> boolean` |
| `UnaryOperator<T>` | `apply` | `T -> T` |
| `BinaryOperator<T>` | `apply` | `(T,T) -> T` |

Primitive specializations exist to avoid boxing: `IntFunction`, `ToIntFunction`, `IntPredicate`, `IntSupplier`, etc.

### 3.3 Examples

```java
Function<String, Integer> len = String::length;
Consumer<String> printer = System.out::println;
Supplier<List<String>> listFactory = ArrayList::new;
Predicate<String> isEmpty = String::isEmpty;
BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;
```

### 3.4 Composing functional interfaces

```java
Function<Integer, Integer> inc = x -> x + 1;
Function<Integer, Integer> dbl = x -> x * 2;

Function<Integer, Integer> incThenDbl = inc.andThen(dbl);   // 1 -> 2 -> 4
Function<Integer, Integer> dblThenInc = inc.compose(dbl);   // 1 -> 2 -> 3

Predicate<String> notEmpty = String::isEmpty.negate();      // or Predicate.not (Java 11)
Predicate<String> longAndNotEmpty = notEmpty.and(s -> s.length() > 5);
```

---

## STEP 4 — Method References

### 4.1 The four kinds

| Kind | Syntax | Example |
|------|--------|---------|
| Static method | `Class::staticMethod` | `Integer::parseInt` |
| Instance method of a specific object | `obj::method` | `System.out::println` |
| Instance method of arbitrary object | `Class::instanceMethod` | `String::toUpperCase` |
| Constructor | `Class::new` | `ArrayList::new` |

### 4.2 Equivalence to lambdas

```java
Function<String, Integer> f1 = s -> Integer.parseInt(s);
Function<String, Integer> f2 = Integer::parseInt;         // same

Function<String, String> g1 = s -> s.toUpperCase();
Function<String, String> g2 = String::toUpperCase;        // same

Supplier<ArrayList<String>> h1 = () -> new ArrayList<>();
Supplier<ArrayList<String>> h2 = ArrayList::new;          // same
```

### 4.3 When method references DON'T work

- When you need to pass extra arguments (`String::substring` won't work as `BiFunction<String,Integer,String>` — use `(s, i) -> s.substring(i)`)
- When the lambda does more than call one method

---

## STEP 5 — Default and Static Methods in Interfaces

### 5.1 Default methods

Add method implementations to interfaces without breaking existing implementations.

```java
interface Greeter {
    void greet(String name);                 // abstract

    default void greetTwice(String name) {   // default
        greet(name);
        greet(name);
    }
}
```

### 5.2 Why they exist

They let Java evolve `Collection` APIs — e.g., `Iterable.forEach`, `List.sort`, `Map.computeIfAbsent` — without breaking every implementing class.

### 5.3 Diamond problem and resolution

If two interfaces provide the same default method, the class **must** override it.

```java
interface A { default void hello() { System.out.println("A"); } }
interface B { default void hello() { System.out.println("B"); } }

class C implements A, B {
    @Override
    public void hello() {
        A.super.hello();  // explicit disambiguation
    }
}
```

Rules:
1. A class method wins over a default method.
2. The most specific interface wins.
3. Otherwise, you must resolve it explicitly.

### 5.4 Static methods in interfaces

```java
interface MathUtil {
    static int square(int x) { return x * x; }
}

MathUtil.square(5); // called via interface name
```

---

## STEP 6 — Stream API: Core Concepts

### 6.1 What is a Stream?

A sequence of elements supporting **declarative** operations. It is **not a data structure** — it doesn't store data.

### 6.2 Stream properties

- **Declarative**: say what, not how
- **Lazy**: intermediate ops run only when a terminal op is invoked
- **Single-use**: consumed after a terminal operation
- **Can be infinite** (with `generate`/`iterate`) — bounded by short-circuiting
- **Can be parallel** — via `.parallelStream()`
- **Non-mutating**: source is not modified

### 6.3 Creating streams

```java
// From collection
List<String> list = Arrays.asList("a", "b", "c");
Stream<String> s1 = list.stream();
Stream<String> s1p = list.parallelStream();

// From array
Stream<String> s2 = Arrays.stream(new String[]{"a", "b"});

// From values
Stream<String> s3 = Stream.of("a", "b", "c");

// From generator (infinite)
Stream<Integer> s4 = Stream.iterate(1, n -> n + 1);   // 1, 2, 3, ...
Stream<Double> s5 = Stream.generate(Math::random);    // random doubles

// From files
Stream<String> s6 = Files.lines(Paths.get("file.txt"));

// From builder
Stream<String> s7 = Stream.<String>builder().add("a").add("b").build();

// IntStream, LongStream, DoubleStream
IntStream nums = IntStream.range(1, 10);      // 1..9
IntStream closed = IntStream.rangeClosed(1, 10); // 1..10
```

### 6.4 Stream pipeline structure

```
Source  →  Intermediate ops (0+)  →  Terminal op (1)
```

```java
list.stream()                          // source
    .filter(s -> s.length() > 1)       // intermediate
    .map(String::toUpperCase)          // intermediate
    .collect(Collectors.toList());     // terminal
```

---

## STEP 7 — Intermediate Operations

Each returns a new `Stream`, so they can be chained. All are **lazy**.

### 7.1 `filter(Predicate<T>)` — keep elements matching predicate

```java
list.stream().filter(s -> s.startsWith("a"));
```

### 7.2 `map(Function<T,R>)` — transform each element

```java
list.stream().map(String::toUpperCase);
list.stream().map(String::length);       // Stream<Integer>
```

Primitive variants: `mapToInt`, `mapToLong`, `mapToDouble` — avoid boxing.

```java
int total = list.stream().mapToInt(String::length).sum();
```

### 7.3 `flatMap(Function<T, Stream<R>>)` — flatten nested streams

```java
List<List<Integer>> nested = Arrays.asList(
    Arrays.asList(1, 2, 3),
    Arrays.asList(4, 5)
);

List<Integer> flat = nested.stream()
    .flatMap(List::stream)
    .collect(Collectors.toList());       // [1,2,3,4,5]
```

### 7.4 `distinct()` — remove duplicates (uses `equals`/`hashCode`)

```java
Stream.of("a", "b", "a").distinct();     // a, b
```

### 7.5 `sorted()` / `sorted(Comparator)`

```java
list.stream().sorted();                            // natural order
list.stream().sorted(Comparator.reverseOrder());
list.stream().sorted(Comparator.comparing(String::length));
```

### 7.6 `limit(long n)` / `skip(long n)`

```java
Stream.iterate(1, n -> n + 1).limit(5);  // 1,2,3,4,5
list.stream().skip(2).limit(3);
```

### 7.7 `peek(Consumer)` — for debugging (careful: lazy!)

```java
list.stream()
    .peek(s -> System.out.println("before: " + s))
    .filter(s -> s.length() > 1)
    .peek(s -> System.out.println("after: " + s))
    .collect(Collectors.toList());
```

`peek` is **not** for side effects; it's for observation during development.

### 7.8 `takeWhile`/`dropWhile`

**Not in Java 8** — these arrived in Java 9. Don't use them in a "Java 8" review.

---

## STEP 8 — Terminal Operations

Terminate the stream and produce a result or side effect. A stream can only be used once.

### 8.1 `forEach(Consumer)` / `forEachOrdered`

```java
list.stream().forEach(System.out::println);
list.parallelStream().forEachOrdered(System.out::println); // preserve order
```

### 8.2 `collect(Collector)` — the most powerful

Covered in **Step 9**.

### 8.3 `reduce` — fold elements into a single result

```java
Optional<Integer> sum = Stream.of(1, 2, 3, 4)
    .reduce((a, b) -> a + b);                  // Optional[10]

int withIdentity = Stream.of(1, 2, 3, 4)
    .reduce(0, Integer::sum);                  // 10

// Parallel-friendly reduce (same identity, same combiner)
int parallelSum = Stream.of(1, 2, 3, 4).parallel()
    .reduce(0, Integer::sum, Integer::sum);
```

### 8.4 `count()`, `min()`, `max()`

```java
long n = list.stream().count();
Optional<String> shortest = list.stream()
    .min(Comparator.comparing(String::length));
Optional<String> longest = list.stream()
    .max(Comparator.comparing(String::length));
```

### 8.5 `anyMatch`, `allMatch`, `noneMatch` — short-circuit

```java
boolean anyNull = list.stream().anyMatch(Objects::isNull);
boolean allShort = list.stream().allMatch(s -> s.length() < 5);
boolean noneEmpty = list.stream().noneMatch(String::isEmpty);
```

### 8.6 `findFirst`, `findAny` — short-circuit, return `Optional`

```java
Optional<String> first = list.stream().findFirst();
Optional<String> any = list.parallelStream().findAny();  // for parallel
```

### 8.7 `toArray`

```java
Object[] arr = list.stream().toArray();
String[] strs = list.stream().toArray(String[]::new);
```

---

## STEP 9 — Collectors (Full Coverage)

### 9.1 Basic collectors

```java
List<String> list  = stream.collect(Collectors.toList());
Set<String>  set   = stream.collect(Collectors.toSet());
List<String> ll    = stream.collect(Collectors.toCollection(ArrayList::new));
String       joined= stream.collect(Collectors.joining(", ", "[", "]"));
```

### 9.2 `toMap` — and duplicate-key handling

```java
Map<Integer, String> m = stream.collect(Collectors.toMap(
    Person::getId,
    Person::getName
));

// Duplicate keys → IllegalStateException unless you provide a merge function
Map<Integer, String> m2 = stream.collect(Collectors.toMap(
    Person::getId,
    Person::getName,
    (existing, replacement) -> existing,   // keep first
    LinkedHashMap::new                     // preserve insertion order
));
```

### 9.3 `groupingBy` — group by a key

```java
Map<String, List<Person>> byDept = stream.collect(
    Collectors.groupingBy(Person::getDepartment)
);
```

### 9.4 `groupingBy` + downstream collectors

```java
// Count per group
Map<String, Long> counts = stream.collect(
    Collectors.groupingBy(Person::getDepartment, Collectors.counting())
);

// Names per group
Map<String, List<String>> namesByDept = stream.collect(
    Collectors.groupingBy(Person::getDepartment,
        Collectors.mapping(Person::getName, Collectors.toList()))
);

// Average salary per group
Map<String, Double> avgSalary = stream.collect(
    Collectors.groupingBy(Person::getDepartment,
        Collectors.averagingInt(Person::getSalary))
);

// Sum per group
Map<String, Integer> totalSalary = stream.collect(
    Collectors.groupingBy(Person::getDepartment,
        Collectors.summingInt(Person::getSalary))
);

// Nested grouping
Map<String, Map<String, List<Person>>> nested = stream.collect(
    Collectors.groupingBy(Person::getDepartment,
        Collectors.groupingBy(Person::getRole))
);

// Ordered grouping
Map<String, List<Person>> ordered = stream.collect(
    Collectors.groupingBy(Person::getDepartment,
        LinkedHashMap::new,
        Collectors.toList())
);
```

### 9.5 `partitioningBy` — split into true/false

```java
Map<Boolean, List<Person>> partition = stream.collect(
    Collectors.partitioningBy(p -> p.getSalary() > 100_000)
);

// With downstream
Map<Boolean, Long> counts = stream.collect(
    Collectors.partitioningBy(p -> p.getSalary() > 100_000,
        Collectors.counting())
);
```

Always returns both `true` and `false` entries.

### 9.6 `summarizingInt` / `summarizingDouble`

```java
IntSummaryStatistics stats = stream.collect(
    Collectors.summarizingInt(Person::getAge)
);
stats.getCount(); stats.getMin(); stats.getMax();
stats.getSum();   stats.getAverage();
```

### 9.7 `collectingAndThen` — post-process the result

```java
List<String> immutable = stream.collect(
    Collectors.collectingAndThen(
        Collectors.toList(),
        Collections::unmodifiableList)
);
```

### 9.8 Custom collector

```java
Collector<String, ?, Set<String>> toImmutableSet = Collector.of(
    HashSet::new,
    Set::add,
    (l, r) -> { l.addAll(r); return l; },
    Collections::unmodifiableSet
);
```

---

## STEP 10 — Optional

### 10.1 What it is

`Optional<T>` is a container that may or may not hold a non-null value. Its purpose: **make nullability explicit in the type**.

### 10.2 Creating

```java
Optional<String> empty   = Optional.empty();
Optional<String> present = Optional.of("hello");           // throws if null
Optional<String> maybe   = Optional.ofNullable(nullableValue);
```

### 10.3 Consuming

```java
optional.isPresent();
optional.isEmpty();          // NOT in Java 8 — added in Java 11
optional.ifPresent(System.out::println);

// Java 8 — use ifPresent + isPresent
if (opt.isPresent()) {
    String s = opt.get();
}

// Better: map / orElse
String name = optional.map(String::toUpperCase).orElse("unknown");
```

### 10.4 `orElse` vs `orElseGet` vs `orElseThrow`

```java
String a = opt.orElse("default");                 // always evaluates arg
String b = opt.orElseGet(() -> computeDefault()); // lazy: evaluates only if empty
String c = opt.orElseThrow(() -> new IllegalStateException()); // throws if empty
```

Use `orElseGet` when the default is expensive.

### 10.5 Common Optional operations

```java
opt.filter(s -> s.length() > 3);
opt.map(String::length);
opt.flatMap(s -> getAnotherOptional(s));
opt.ifPresent(System.out::println);
```

### 10.6 Optional anti-patterns

- **Do not use Optional as a field type** — it's meant for return values.
- **Do not use Optional in method parameters** — overload instead.
- **Do not call `get()` without checking** — use `orElse`/`orElseGet`/`orElseThrow`.
- **Do not wrap collections in Optional** — return empty collection instead.
- **Optional is not Serializable** — don't put it in DTOs.

---

## STEP 11 — Java 8 Date/Time API (`java.time`)

### 11.1 Why a new API

The old `Date`/`Calendar` was mutable, not thread-safe, error-prone (month starting at 0), and confusing (mixing date and instant).

New API is:
- **Immutable**
- **Thread-safe**
- **Fluent**
- **Clear separation**: `LocalDate`, `LocalTime`, `LocalDateTime`, `ZonedDateTime`, `Instant`

### 11.2 LocalDate / LocalTime / LocalDateTime

```java
LocalDate date     = LocalDate.of(2024, 3, 15);
LocalTime time     = LocalTime.of(14, 30);
LocalDateTime dt   = LocalDateTime.of(date, time);

LocalDate now      = LocalDate.now();
LocalDate tomorrow = now.plusDays(1);
LocalDate nextWeek = now.plusWeeks(1);
LocalDate prevMon  = now.minusMonths(1);

date.getYear(); date.getMonth(); date.getMonthValue();
date.getDayOfWeek(); date.getDayOfMonth();
date.isLeapYear();
```

### 11.3 ZonedDateTime — time zones

```java
ZoneId tokyo = ZoneId.of("Asia/Tokyo");
ZonedDateTime zdt = ZonedDateTime.of(dt, tokyo);

ZonedDateTime inNy = zdt.withZoneSameInstant(ZoneId.of("America/New_York"));
```

### 11.4 Instant — machine time

```java
Instant start = Instant.now();
// ... do work
Duration elapsed = Duration.between(start, Instant.now());
elapsed.toMillis();

Instant epoch = Instant.ofEpochMilli(0);
```

### 11.5 Duration and Period

```java
Duration d = Duration.ofMinutes(90);   // time-based
d.toHours();                           // 1

Period p = Period.ofDays(30);          // date-based
LocalDate in30Days = LocalDate.now().plus(p);
```

### 11.6 Formatting and parsing

```java
DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
String s = LocalDateTime.now().format(fmt);
LocalDateTime parsed = LocalDateTime.parse("2024-03-15 14:30", fmt);

// ISO formats built-in
DateTimeFormatter.ISO_LOCAL_DATE;
```

### 11.7 Interoperability with legacy

```java
Date legacy = Date.from(Instant.now());
Instant inst = legacy.toInstant();

Calendar cal = Calendar.getInstance();
ZonedDateTime zdt = ZonedDateTime.ofInstant(cal.toInstant(), cal.getZone());
```

### 11.8 Adjusters

```java
LocalDate firstOfMonth = LocalDate.now()
    .with(TemporalAdjusters.firstDayOfMonth());

LocalDate nextMonday = LocalDate.now()
    .with(TemporalAdjusters.next(DayOfWeek.MONDAY));
```

---

## STEP 12 — CompletableFuture

### 12.1 What it is

`CompletableFuture<T>` implements `Future<T>` **and** `CompletionStage<T>`. It supports:
- Non-blocking composition of async tasks
- Chaining, combining, error handling

### 12.2 Creating async tasks

```java
CompletableFuture<String> supply = CompletableFuture.supplyAsync(() -> "value");
CompletableFuture<Void>   run    = CompletableFuture.runAsync(() -> System.out.println("hi"));

// Default executor: ForkJoinPool.commonPool()
// For blocking I/O, pass a dedicated executor:
ExecutorService executor = Executors.newFixedThreadPool(10);
CompletableFuture<String> withExec = CompletableFuture.supplyAsync(
    () -> callRemoteService(), executor);
```

### 12.3 Transformations

```java
// thenApply: T -> U (synchronous continuation)
future.thenApply(String::toUpperCase);

// thenApplyAsync: same but on a pool
future.thenApplyAsync(String::toUpperCase, executor);

// thenCompose: T -> CompletableFuture<U> (flattens)
future.thenCompose(id -> loadUserAsync(id));
```

### 12.4 Combining two futures

```java
CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> "Alice");
CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> "Smith");

CompletableFuture<String> full = f1.thenCombine(f2, (a, b) -> a + " " + b);

// thenAcceptBoth: run a consumer when both complete
f1.thenAcceptBoth(f2, (a, b) -> System.out.println(a + b));

// runAfterBoth: run a runnable when both complete
f1.runAfterBoth(f2, () -> System.out.println("both done"));
```

### 12.5 Either composition

```java
f1.applyToEither(f2, result -> "first = " + result);   // whichever finishes first
f1.acceptEither(f2, System.out::println);
f1.runAfterEither(f2, () -> System.out.println("one done"));
```

### 12.6 allOf / anyOf

```java
// Wait for all
CompletableFuture<Void> all = CompletableFuture.allOf(f1, f2, f3);

CompletableFuture<List<String>> results = all.thenApply(v ->
    Stream.of(f1, f2, f3).map(CompletableFuture::join).collect(Collectors.toList()));

// Wait for any
CompletableFuture<Object> any = CompletableFuture.anyOf(f1, f2, f3);
```

Note: `allOf` returns `Void` — you must `join()` each future to get results.

### 12.7 Exception handling

```java
// exceptionally — fallback value
future.exceptionally(ex -> "fallback");

// handle — transform result OR exception
future.handle((result, ex) -> ex != null ? "error" : result);

// whenComplete — observe without changing
future.whenComplete((result, ex) -> {
    if (ex != null) log.error("failed", ex);
});
```

### 12.8 Realistic pipeline

```java
ExecutorService pool = Executors.newFixedThreadPool(8);

CompletableFuture<OrderSummary> pipeline =
    CompletableFuture.supplyAsync(() -> loadOrder(orderId), pool)
        .thenCompose(order -> CompletableFuture.supplyAsync(
            () -> loadCustomer(order.getCustomerId()), pool))
        .thenCombine(
            CompletableFuture.supplyAsync(() -> loadInventory(orderId), pool),
            (customer, inventory) -> new OrderSummary(customer, inventory))
        .exceptionally(ex -> {
            log.error("pipeline failed", ex);
            return OrderSummary.empty();
        })
        .whenComplete((s, ex) -> pool.shutdown());
```

### 12.9 Pitfalls

- `join()`/`get()` block — defeats the purpose of async composition
- Don't run **blocking I/O** on `commonPool`
- Java 8 **lacks `orTimeout` / `completeOnTimeout`** (added in Java 9)
- Exceptions skip subsequent stages until a stage handles them

---

## STEP 13 — New Map API Methods

Several useful default methods were added to `Map` in Java 8.

```java
Map<String, Integer> m = new HashMap<>();

// getOrDefault
m.getOrDefault("key", 0);

// putIfAbsent
m.putIfAbsent("a", 1);

// computeIfAbsent — create value if absent
m.computeIfAbsent("b", k -> k.length());

// computeIfPresent — update value if present
m.computeIfPresent("a", (k, v) -> v + 1);

// compute — update or create
m.compute("c", (k, v) -> v == null ? 1 : v + 1);

// merge — great for frequency counting
m.merge("d", 1, Integer::sum);

// forEach
m.forEach((k, v) -> System.out.println(k + " = " + v));

// replaceAll
m.replaceAll((k, v) -> v * 2);

// remove
m.remove("a", 5);   // removes only if current value is 5
```

### Idiomatic word count

```java
Map<String, Integer> freq = new HashMap<>();
for (String w : words) freq.merge(w, 1, Integer::sum);
```

---

## STEP 14 — Other Java 8 Features

### 14.1 Repeating annotations

Same annotation can be applied multiple times.

```java
@Schedule(dayOfMonth = 1)
@Schedule(dayOfMonth = 15)
class Payroll {}

// Container annotation:
@Repeatable(Schedules.class)
@interface Schedule { int dayOfMonth(); }
@interface Schedules { Schedule[] value(); }
```

### 14.2 Type annotations

Annotations can be applied to any **type use**, enabling tools like the Checker Framework.

```java
@NonNull String name;
List<@NonNull String> names;
```

### 14.3 Parameter names

`javac -parameters` stores parameter names in bytecode — useful for reflection-based frameworks.

### 14.4 Base64 API

```java
String encoded = Base64.getEncoder().encodeToString("hello".getBytes());
byte[] decoded = Base64.getDecoder().decode(encoded);
```

### 14.5 Nashorn JavaScript engine

JVM script engine for JavaScript. (Deprecated in Java 11, removed in Java 15 — treat as legacy.)

### 14.6 `String.join` and `String.chars`

```java
String joined = String.join(", ", "a", "b", "c");   // "a, b, c"
IntStream codes = "abc".chars();
```

### 14.7 `Comparator` enhancements

```java
Comparator<Person> byDeptThenName =
    Comparator.comparing(Person::getDepartment)
              .thenComparing(Person::getName);

list.sort(byDeptThenName);
list.sort(Comparator.nullsLast(Comparator.naturalOrder()));
```

### 14.8 `Objects` utility additions

```java
Objects.requireNonNull(x, "x must not be null");
Objects.isNull(x);
Objects.nonNull(x);
```

---

## STEP 15 — Parallel Streams

### 15.1 Turning on parallelism

```java
list.parallelStream()
list.stream().parallel()
```

### 15.2 How they work

- Use `ForkJoinPool.commonPool()` (size = #cores - 1)
- Split the source via `Spliterator`
- Process chunks in parallel
- Combine results

### 15.3 When to use

✅ CPU-bound work
✅ Large, easily splittable data
✅ Stateless, side-effect-free lambdas

❌ Blocking I/O
❌ Small collections
❌ Ordered results sensitive to performance
❌ Stateful or non-thread-safe lambdas

### 15.4 Pitfalls

- **Orderedness**: ordered sources (`List`, arrays) have extra work — use `unordered()` if order doesn't matter
- **Common pool contention**: blocking tasks stall everything
- **Shared mutable state**: avoid; not thread-safe
- **`forEach` doesn't preserve order** — use `forEachOrdered`

---

## STEP 16 — Common Pitfalls and Best Practices

### Lambdas
- Capture only effectively final variables
- Prefer method references over simple lambdas
- Don't swallow exceptions inside lambdas

### Streams
- Use primitive streams (`IntStream`, `DoubleStream`) when possible — avoid boxing
- Don't reuse a stream
- Lazy evaluation means no output until terminal op
- Don't `collect` just to iterate — use `forEach`

### Collectors
- Always give `toMap` a merge function when duplicates are possible
- Use `LinkedHashMap` supplier if encounter order matters for `groupingBy`
- Use `collectingAndThen` for immutable results

### Optional
- Only for **return types**
- Prefer `orElseGet` over `orElse` for expensive defaults
- Don't `get()` without `isPresent()`

### Date/Time
- Always prefer `java.time` over `Date`/`Calendar`
- Store timestamps as `Instant` in databases, convert to `ZonedDateTime` only for display

### CompletableFuture
- Never run blocking I/O on the common pool
- Use `thenCompose` when the function returns a future
- Use `allOf` + `join` to gather multiple results

---

## STEP 17 — Quick Review Checklist

After this walkthrough, you should be able to:

**Lambdas & Functional Interfaces**
- [ ] Write a lambda in all syntax variants
- [ ] Know the standard functional interfaces and when to use each
- [ ] Use `andThen`, `compose`, `and`, `or`, `negate`

**Method References**
- [ ] Recognize all four kinds
- [ ] Convert a lambda to a method reference when possible

**Interfaces**
- [ ] Add default methods without breaking implementors
- [ ] Resolve diamond conflicts

**Streams**
- [ ] Build a pipeline from any source
- [ ] Use all intermediate ops correctly
- [ ] Use all terminal ops including short-circuiting ones

**Collectors**
- [ ] Use `groupingBy` + downstream collectors fluently
- [ ] Handle `toMap` collisions
- [ ] Post-process with `collectingAndThen`
- [ ] Write a custom `Collector`

**Optional**
- [ ] Use the correct accessor
- [ ] Avoid every anti-pattern

**Date/Time**
- [ ] Pick the right type (`LocalDate` vs `ZonedDateTime` vs `Instant`)
- [ ] Format and parse
- [ ] Interoperate with legacy classes

**CompletableFuture**
- [ ] Compose with `thenCompose` / `thenCombine`
- [ ] Combine many with `allOf`
- [ ] Handle errors with `exceptionally` / `handle` / `whenComplete`

**Parallel Streams**
- [ ] Know when not to use them

---

This covers every Java 8 core feature end-to-end. If you want, I can now:
- Turn this into **flashcards** (Q/A pairs)
- Produce a **1-page cheat sheet**
- Give you a **20-question quiz** with answers
- Deep dive into any single step (e.g., custom `Spliterator`, advanced `Collector`, or `CompletableFuture` backpressure patterns)



<!-- SOURCE: 4.md -->
# File: 4.md

# File: /pragraming/javaCore/java8/4.md

# Java 8 Core — Deep Dive, Step by Step (English)

I'll continue from where I stopped (mid Step 3) and go deep on every step. Depth here means **JVM mechanics, source-level behavior, and production traps**, not usage recipes.

---

## Step 1 — Design Motivation (recap, deep)

Two forces shaped Java 8:

1. **Cheap function objects without class-file explosion.** Pre-8, every anonymous class produced a separate `.class` file, was loaded eagerly, and inflated the method area. Java 8 replaced this with `invokedynamic` + runtime generation.
2. **Data-parallel collection processing without hand-rolled threads.** Streams move the burden of partitioning, merging, and work-stealing into `Spliterator` + `ForkJoinPool`, so the developer writes declarative pipelines.

Every remaining step is a consequence of these two.

---

## Step 2 — Lambdas: `invokedynamic`, not anonymous classes (deep)

### Compile time
- The lambda body is hoisted into a **private synthetic method** named like `lambda$main$0`.
- The lambda expression itself compiles to a single `invokedynamic` instruction whose bootstrap method is `LambdaMetafactory.metafactory`.
- Arguments to the bootstrap: the **functional interface method type**, the **implementation method type** (the `lambda$...` method), the **instantiated method type** (post-generics type, e.g. `(String)boolean`), and captured arguments.

### Runtime
- First execution: the JVM calls the bootstrap method. `LambdaMetafactory` uses ASM to **generate a class in memory** implementing the functional interface, whose method delegates to the `lambda$...` method via a `MethodHandle`.
- The bootstrap returns a `CallSite` bound to an instance of that generated class (or a `MethodHandle` factory for capturing lambdas). Subsequent calls go straight through the `CallSite` — **the bootstrap runs only once per call site**.
- No `.class` file is written; the generated class has no name you can reference from Java code.

### Consequences you must know

| Situation | Behavior | Production implication |
|-----------|----------|------------------------|
| Non-capturing lambda (e.g. `String::isEmpty`) | The generated instance is typically **cached** — same object returned each evaluation | Safe to compare identity, low allocation |
| Capturing lambda (captures `this` or effectively-final locals) | A **new instance is allocated per evaluation** | In hot loops this shows up in allocation profiles |
| First invocation | Bootstrap + class generation | Contributes to cold-start latency; relevant for serverless / short-lived processes |
| Debugging | Stack traces show `lambda$...` synthetic methods, not user-friendly names | Use `-XX:+ShowHiddenFrames` (11+) or rely on source mapping |

### Why this matters in reviews
- "Does this lambda allocate?" — the most common interview follow-up. Answer: **non-capturing is likely cached, capturing is not guaranteed to be.**
- Lambdas targeting `Serializable` functional interfaces work but force `LambdaMetafactory` down the `altMetafactory` path and generate `$deserializeLambda$` — slower and less optimized. Avoid unless you truly need serialization.

---

## Step 3 — Functional Interfaces: the SAM contract (deep)

### SAM = target type, not a decorator
`@FunctionalInterface` only enforces at compile time that exactly one abstract method exists. Default and static methods don't count. It generates **no runtime behavior**.

### Erasure vs instantiated method type
This is the subtle part. At the bytecode level:

```java
@FunctionalInterface interface F<T> { T apply(T t); }
```

compiles to a method `Object apply(Object)` (erasure). When you write:

```java
F<String> f = s -> s.toUpperCase();
```

the **instantiated method type** is `(String)String`. `LambdaMetafactory` receives both types and **inserts adaptation** — casts, boxing, unboxing — inside the generated class. This is why lambdas can be assigned to generic functional interfaces without you writing casts.

### Adaptation rules (compile time, verified at link time)
- Widening reference conversions are allowed.
- Primitive widening is allowed.
- **Boxing/unboxing is allowed** but silently allocates for boxed paths.
- Return covariance is allowed.
- **Nothing else.** No exception narrowing beyond what the target declares.

### Why primitive specializations exist
`Function<Integer,Integer>` for arithmetic triggers boxing on every element. `IntUnaryOperator` avoids that. Streams mirror this with `mapToInt`/`mapToDouble` and `IntStream`/`DoubleStream`. **In hot loops, always prefer the primitive specialization** — the JIT can eliminate some boxing, but not all (especially when the values escape).

### Composing functional interfaces — semantics
```java
Function<Integer,Integer> f = x -> x + 1;
Function<Integer,Integer> g = x -> x * 2;
f.andThen(g).apply(3);  // g(f(3))  = 8
g.compose(f).apply(3);  // g(f(3))  = 8  (equivalent here)
```

For `Predicate`:
```java
p.and(q)   // short-circuits: if p is false, q is not evaluated
p.or(q)    // short-circuits: if p is true, q is not evaluated
p.negate() // logical not
```

Short-circuiting semantics matter when the right-hand predicate has side effects or is expensive.

### Serializable lambdas
```java
Runnable r = (Runnable & Serializable) () -> {};
```
This creates an **intersection type**, changes the bootstrap to `altMetafactory`, and generates a `writeReplace` that uses `$deserializeLambda$`. Works, but **slower to link and larger bytecode** — don't do it by default.

---

## Step 4 — Method References: `MethodHandle` kinds (deep)

Method references compile to the **same `invokedynamic` machinery** as lambdas, but the bootstrap's implementation handle points at a **direct `MethodHandle`** (no `lambda$...` wrapper needed).

### The four kinds map to `MethodHandle` kinds

| Java syntax | MethodHandle kind | Arity trick |
|-------------|-------------------|-------------|
| `Integer::parseInt` | `REF_invokeStatic` | Straight call |
| `System.out::println` (bound receiver) | `REF_invokeVirtual` on a **bound receiver** | Receiver stored in the handle |
| `String::toUpperCase` (unbound receiver) | `REF_invokeVirtual` on a **leading argument** | First arg becomes receiver |
| `ArrayList::new` | `REF_newInvokeSpecial` | Constructor |

### Bound vs unbound — the classic confusion

```java
Function<String,String> a = s -> s.toUpperCase();  // unbound: receiver is the arg
Supplier<String>       b = "hello"::toUpperCase;   // bound:   receiver is captured
```
`b.get()` always returns `"HELLO"` because the receiver is baked into the handle.

### Arity rules
- A method ref has the **same effective arity** as the target functional interface.
- `String::substring` cannot be a `BiFunction<String,Integer,String>` **directly**, because `substring` has an overload ambiguity (`substring(int)` vs `substring(int,int)`). You must disambiguate:
  ```java
  BiFunction<String,Integer,String> f = (s, i) -> s.substring(i);
  ```

### Array constructor references
`String[]::new` is not a real constructor handle — the compiler emits a **synthetic static method** that does `newarray` + returns the array, and the method ref targets that. Same mechanism as `new String[n]` in a lambda.

### Production guidance
- Prefer method refs when the lambda is **exactly one call with no extra logic**.
- If you ever need to name the receiver or rearrange arguments, use a lambda — method refs will silently fail to compile or pick the wrong overload.

---

## Step 5 — Default & Static Interface Methods (deep)

### Bytecode reality
- **Default methods** are compiled as **non-abstract instance methods** in the interface. Implementing classes inherit them. An implementing class that overrides them behaves normally. If two interfaces both provide a default with the same signature, the compiler refuses to compile the class until you resolve it.
- **Static methods** are compiled as `invokestatic` in the interface. They are **not inherited** by implementing classes; you must call them as `InterfaceName.staticMethod()`.

### Diamond resolution rules (JLS 9.4.1)
1. Class method wins over interface default.
2. **Most specific interface** wins (an interface that extends the other).
3. Otherwise, the class must override and use `InterfaceName.super.method()` to pick one.

```java
interface A { default String hi() { return "A"; } }
interface B { default String hi() { return "B"; } }
class C implements A, B {
    @Override public String hi() { return A.super.hi() + B.super.hi(); }
}
```

### Object methods cannot be default
You **cannot** declare `default boolean equals(Object o)` or `default int hashCode()` or `default String toString()`. The compiler rejects it: `Object` methods are already provided by every class and JLS forbids interface defaults for them. This is why "default `equals` for value objects" wasn't possible — leading to `record` in Java 16.

### Binary compatibility guarantee
Adding a default method to an interface is **binary compatible** with existing implementors — this is the reason the `Collection` API could add `forEach`, `stream`, `removeIf` in Java 8 without breaking the world. Adding an **abstract** method is not compatible (every implementor breaks).

### Interaction with functional interfaces
A functional interface may have **many default and static methods** — SAM count ignores them. But if you add a **default method that happens to share a signature with a class's existing method**, the class's method wins — which sometimes causes the default never to run. This is the "default method silently ignored" trap.

---

## Step 6 — Stream Internals (deep)

### The pipeline is a linked list of stages
```java
list.stream().filter(p).map(f).collect(toList());
```
constructs:
```
Head (source Spliterator)
   └─ StatelessOp (filter)
        └─ StatelessOp (map)
             └─ TerminalOp (collect)
```

- `list.stream()` creates a `Head` stage; `spliterator()` is stored.
- Each intermediate op wraps the previous stage — **no data flows yet**.
- The terminal op calls `evaluate`, which either:
    - **Sequential**: builds a **Sink chain** and pushes elements through it.
    - **Parallel**: wraps the head spliterator in a `ForkJoinTask`, recursively `trySplit`s it, and each leaf pushes through its own Sink.

### Sink: the push model
`Sink<T>` is the internal interface:
```java
interface Sink<T> extends Consumer<T> {
    default void begin(long size) {}
    default void end() {}
    default boolean cancellationRequested() { return false; }
    default void accept(int value) { ... }   // primitive variants
}
```
Each op's `opWrapSink(downstream)` returns a new Sink that, when its `accept` is called, applies its own logic and optionally forwards to `downstream.accept`.

**This is why streams are lazy and single-pass:** the Sink chain is built once per terminal evaluation and consumed once. The `linkedOrConsumed` flag throws `IllegalStateException` on reuse.

### Spliterator characteristics
A `Spliterator` advertises:
- `ORDERED` — encounter order meaningful (arrays, `List`).
- `DISTINCT` — no duplicates (Set).
- `SORTED` — sorted by a comparator (TreeSet, `sorted()`).
- `SIZED` — exact size known (arrays, ArrayList); enables `toArray` optimization.
- `SUBSIZED` — all child spliterators are also `SIZED`; required for good parallel splitting.
- `NONNULL` — no nulls.
- `CONCURRENT` — source is safe to modify concurrently (rare).
- `IMMUTABLE` — source cannot be modified.

**Streams use these flags to skip work**: `distinct()` on a `DISTINCT` source is a no-op; `sorted()` on a `SORTED` source is a no-op; `count()` on a `SIZED` stream without size-changing ops short-circuits.

### Infinite streams and short-circuiting
```java
Stream.iterate(1, n -> n + 1).limit(5)   // OK — limit makes it finite
Stream.iterate(1, n -> n + 1).sorted()   // HANGS — sorted needs everything
```

Short-circuit terminals (`findFirst`, `anyMatch`, `limit`) propagate a `cancellationRequested` signal **up the Sink chain**, stopping the source spliterator from producing more elements.

### Sequential vs parallel — same object, different flag
`stream()` and `parallelStream()` produce the **same pipeline**; only `isParallel()` differs. `parallel()` / `sequential()` on an existing stream **mutate that flag on the current pipeline**. Calling both is legal but confusing — the last call wins.

---

## Step 7 — Intermediate Operations: stateful vs stateless (deep)

| Op | Stateful? | Notes |
|----|-----------|-------|
| `filter` | stateless | Sink wrapper; short-circuits in parallel via `cancellationRequested` |
| `map` | stateless | Sink wrapper |
| `flatMap` | **stateful-ish** | Maintains the inner stream iterator; does not short-circuit downstream well |
| `mapToInt` etc. | stateless | Primitive Sink; avoids boxing |
| `peek` | stateless | **Debug only**; parallel execution order undefined |
| `distinct` | **stateful** | Holds `HashSet` (or `LinkedHashSet` if `ORDERED`); memory O(distinct) |
| `sorted` | **stateful** | Buffers all elements into an array; memory O(n); parallel uses parallel sort |
| `limit` | **stateful** | Counter; in parallel requires coordination (uses a barrier) |
| `skip` | **stateful** | Counter; parallel uses a `SliceSpliterator` |

### `flatMap` caveat
`flatMap` flattens, but **it does not support short-circuiting cleanly**. `stream.flatMap(...).limit(10)` will stop after 10 *outputs*, but `flatMap` may have already produced many inner-stream elements because the Sink boundary is buffered. This is why Java 9's `takeWhile` is not easily emulated with `flatMap`.

### `sorted` in parallel
Parallel `sorted` doesn't stream — it **collects all elements** into a `Node` tree, then does a parallel sort, then pushes to the downstream Sink. **A `sorted()` in a pipeline with an infinite source will OOM, not hang gracefully.**

### `distinct` in parallel
`distinct` on a `DISTINCT` source is a no-op. On a non-distinct parallel stream, it uses a **concurrent set** in the combiner phase, then preserves order at the end if `ORDERED`.

### `peek` in parallel
`peek` calls the consumer on whatever thread happens to be processing that element. **Order is not guaranteed and interleaving is arbitrary.** Never use `peek` for state mutations. It's actually a good tool to *see* how many threads are touching your stream.

---

## Step 8 — Terminal Operations (deep)

### `forEach` vs `forEachOrdered`
- `forEach` — no order guarantee, especially in parallel; may run on multiple threads.
- `forEachOrdered` — forces ordered delivery even in parallel; **serializes the downstream**, killing most parallelism benefit if the downstream is the bottleneck.

### `reduce` overloads
```java
// 1-arg: Optional<T> — no identity, so empty stream returns empty Optional
Optional<Integer> sum1 = s.reduce(Integer::sum);

// 2-arg: T identity — empty stream returns identity
Integer sum2 = s.reduce(0, Integer::sum);

// 3-arg: T identity, T->T accumulator, T->T combiner (parallel)
Integer sum3 = s.reduce(0, Integer::sum, Integer::sum);
```

**Contract** for the 3-arg form:
- `identity` must be an identity for the accumulator: `accumulator.apply(identity, x) == x`.
- `accumulator` must be **associative**: `(a ⊙ b) ⊙ c == a ⊙ (b ⊙ c)`.
- `combiner` must combine two partial results correctly.

Violating these produces **non-deterministic results in parallel** — you won't see the bug in sequential code.

### `collect` — mutable reduction
`collect` takes a `Collector` (or three functions). It's **not the same as `reduce`**: `collect` mutates an accumulator, `reduce` is meant to be non-mutating. Use `collect` when accumulating into a mutable container (`List`, `Map`, `StringBuilder`).

### Short-circuit terminals
`anyMatch`, `allMatch`, `noneMatch`, `findFirst`, `findAny` set the sink's `cancellationRequested` → source stops. **`findAny` in parallel returns the first completed element**, not necessarily the first in encounter order — which is faster.

### `count()`
On a `SIZED` stream with only stateless intermediate ops, `count()` is O(1) — it reads the spliterator size. `filter` breaks `SIZED`, so `count()` becomes O(n) after a filter. This surprises people who use `count()` after `distinct()`.

---

## Step 9 — Collectors: contract and internals (deep)

### The `Collector` interface
```java
interface Collector<T, A, R> {
    Supplier<A>                  supplier();
    BiConsumer<A, T>             accumulator();
    BinaryOperator<A>            combiner();
    Function<A, R>               finisher();
    Set<Characteristics>         characteristics();
}
```
- **A** is the mutable accumulator type.
- **R** is the result type.
- In parallel, each thread creates its own **A** via `supplier`, accumulates locally, then `combiner` merges pairs.

### Characteristics
| Flag | Meaning |
|------|---------|
| `CONCURRENT` | Accumulator is thread-safe; combiner can be skipped and all threads write into one A |
| `UNORDERED` | Order doesn't matter; enables optimizations |
| `IDENTITY_FINISH` | `finisher` is `a -> a`; result cast is a no-op; enables a fast path |

`toList()`, `toSet()`, `toMap()` are **not** `IDENTITY_FINISH` in Java 8 because they defensively copy — small but real overhead.

### `toMap` internals
- Uses `HashMap` (or the supplier you give).
- **Throws NPE if any value is null.** This is the #1 `toMap` surprise:
  ```java
  list.stream().collect(Collectors.toMap(k, v -> null));  // NullPointerException
  ```
  If nulls are possible, filter them, or use `forEach` + `map.put`.
- Duplicate key → `IllegalStateException` **unless you provide a merge function**. The merge function receives `(oldValue, newValue)`.

### `groupingBy` internals
- Classifier function → key.
- Downstream collector → value.
- **Null keys** → `NullPointerException` (classifier result is passed to `Map.put` which forbids null in `HashMap`... actually `HashMap` allows null keys; the NPE comes from `Objects.requireNonNull` inside `groupingBy`'s implementation). Either way: **avoid null keys**.
- Default map is `HashMap` → **encounter order lost**. Use the 3-arg overload with `LinkedHashMap::new` to preserve order.

### `partitioningBy`
- Always returns **exactly two** entries: `false` and `true`.
- Predicate must be non-null and non-throwing.
- Faster than `groupingBy` with a boolean classifier because it's specialized.

### `summarizingInt` / `averageingInt` / `summingInt`
Use a specialized collector — the generic `reduce` version allocates `Optional` for empty streams and boxes.

### `collectingAndThen`
Post-processes the collector's result. Idiomatic for immutability:
```java
collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
```
(Java 10's `Collectors.toUnmodifiableList` does this in one shot — not available in 8.)

### Custom `Collector` — production example
```java
public static <T> Collector<T, ?, List<T>> toImmutableList() {
    return Collector.of(
        ArrayList::new,
        List::add,
        (l, r) -> { l.addAll(r); return l; },
        Collections::unmodifiableList
    );
}
```
Note the **combiner mutates `l` and returns it** — do not allocate a new list per combine, that's O(n²).

---

## Step 10 — `Optional` (deep)

### It is a **value-based class**
- Two `Optional` instances with equal contents are **equal but not necessarily identical**.
- **Never** use `==`, **never** synchronize on it, **never** use it as a `HashMap` key with identity semantics.
- Java's future versions may inline value-based classes (Project Valhalla); relying on identity will break.

### Why `Optional.of(null)` throws
`Optional.of` calls `Objects.requireNonNull` — that's the whole point of `Optional` (make null explicit). If you might pass null, use `ofNullable`.

### `orElse` vs `orElseGet` — measured
```java
// orElse: argument is ALWAYS evaluated
opt.orElse(expensiveDefault());     // calls expensiveDefault even when opt is present

// orElseGet: supplier is only invoked when empty
opt.orElseGet(() -> expensiveDefault());
```
The first is a **real, common, silent performance bug**. In code reviews, always flag `orElse` where the default is non-trivial.

### Composition
```java
opt.map(String::trim)          // Optional<String>, empty if opt empty
   .filter(s -> !s.isEmpty())  // Optional<String>
   .flatMap(this::parse)       // Optional<U>; flatMap to avoid Optional<Optional<U>>
   .orElseThrow(() -> new IllegalArgumentException("bad input"));
```

### Primitive variants
`OptionalInt`, `OptionalLong`, `OptionalDouble` exist to avoid boxing in numeric pipelines:
```java
IntStream.range(0, 10).filter(i -> i % 2 == 0).findFirst();  // OptionalInt
```
`OptionalInt.getAsInt()` instead of `get()`.

### Anti-patterns (must know)
| Anti-pattern | Why |
|--------------|-----|
| Optional as a field | Not `Serializable`; increases memory; defeats value semantics |
| Optional as method parameter | Use overloading or `@NonNull` conventions instead; callers must still wrap |
| `Optional<List<T>>` | Return empty collection instead |
| `optional.get()` without check | Throws `NoSuchElementException` |
| `Optional` in DTOs / JSON | Serializes as `{"present":true}` — confusing |
| Nested `Optional<Optional<X>>` | Use `flatMap` |

### Interaction with Streams
```java
// Pre-Java 9 idiom
Stream<Optional<User>> users = ...;
List<User> present = users.filter(Optional::isPresent)
                          .map(Optional::get)
                          .collect(Collectors.toList());

// Java 9+ has Optional.stream() for a cleaner flatMap; not in 8.
```

---

## Step 11 — `java.time` (deep)

### Immutability is the entire design
Every `plus*`, `minus*`, `with*`, `truncatedTo`, `atZone` returns a **new instance**. This is why it's thread-safe. If you see code that does:
```java
date.plusDays(1);       // BUG: result discarded
```
the compiler won't warn you — the value is silently lost. **Always assign.**

### Internal representation (source-level)
| Type | Fields |
|------|--------|
| `LocalDate` | `int year`, `short month`, `short day` (actually `long` packed — implementation detail) |
| `LocalTime` | `byte hour, minute, second`, `int nano` |
| `LocalDateTime` | `LocalDate date` + `LocalTime time` |
| `Instant` | `long seconds`, `int nanos` |
| `ZonedDateTime` | `LocalDateTime dateTime`, `ZoneOffset offset`, `ZoneId zone` |
| `OffsetDateTime` | `LocalDateTime dateTime`, `ZoneOffset offset` |
| `Duration` | `long seconds`, `int nanos` — **time-based only** |
| `Period` | `int years, months, days` — **date-based** |

**Critical distinction**: `Duration` represents a fixed amount of elapsed time; `Period` represents calendar-relative amounts. `Duration.ofDays(30) != Period.ofMonths(1)` — one is 720 hours, the other depends on which month.

### Zone rules and DST
`ZoneRules` handles DST. Two traps:

```java
LocalDateTime dstGap = LocalDateTime.of(2024, 3, 10, 2, 30);  // 2:30 doesn't exist in US/Eastern
ZonedDateTime zdt = dstGap.atZone(ZoneId.of("America/New_York"));
// zdt is adjusted forward to 03:30 — NOT an exception
```

```java
ZonedDateTime overlap = ... // 1:30 AM on Nov 3, 2024 is ambiguous (2:30 in US/Eastern)
```

If you care about correctness, use `ZoneId.of(...).getRules().getTransition(...)` or parse with `ZonedDateTime.parse(..., formatter)` which handles the gap/overlap policy.

### `DateTimeFormatter` is thread-safe
Unlike `SimpleDateFormat`, which is **not** thread-safe, `DateTimeFormatter` is immutable and safe to share. This alone is worth migrating for.

Parsing pitfalls:
- `DateTimeFormatter.ofPattern("yyyy-MM-dd")` uses **`yyyy` = week-based year**, not calendar year. Use **`uuuu`** for calendar year. This is a very common bug with `ResolveStyle` defaults.
- Lenient vs strict: default is lenient. `DateTimeFormatter.ISO_LOCAL_DATE` is strict.

### Temporal adjusters & queries
```java
LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));

// Custom query
LocalDate.now().query(temporal -> temporal.get(ChronoField.DAY_OF_WEEK) == 1);
```

### Legacy bridge
```java
Instant i = legacyDate.toInstant();
Date d = Date.from(i);

// Do NOT bridge via getYear/getMonth — those are timezone-dependent and broken.
```

---

## Step 12 — `CompletableFuture` (deep)

### Internal state machine
`CompletableFuture` holds:
- A single `volatile Object result` — either the value, an `AltResult` wrapping a `Throwable`, or a `Completion` stack node.
- A **stack of dependent actions** (linked via CAS). Each action knows how to run when the future completes.

When you call `thenApply(fn)`, a `UniApply` node is pushed onto the current CF's stack, and it returns a **new CF** that `UniApply` will complete when the current CF finishes.

### Completion propagation
1. `complete(value)` CAS-sets `result` and calls `postComplete()`, which drains the stack.
2. Each node reads the source result, runs its function, and calls `complete` on its own CF.
3. This propagation is **iterative, not recursive** — avoids stack overflow on long chains.

### `thenApply` vs `thenApplyAsync` — the real difference
- `thenApply` runs the function on **whatever thread completed the previous stage** (or the caller, if the previous stage is already done).
- `thenApplyAsync(fn)` always submits to the common pool (or a given executor).

**Production trap**: `thenApply` on a CF that's completed by a blocking task runs your continuation on **that blocking thread's stack**. If the blocking thread is from a small pool, you can starve it.

### `thenCompose` — must flatten
```java
// WRONG: gives CompletableFuture<CompletableFuture<U>>
cf.thenApply(id -> loadUserAsync(id));

// RIGHT: flattens
cf.thenCompose(id -> loadUserAsync(id));
```
`thenCompose`'s function must return a `CompletableFuture`. The implementation registers a dependent that completes the outer CF when the inner CF completes — no allocation of `CF<CF<U>>`.

### `thenCombine` — two independent futures
```java
a.thenCombine(b, (x, y) -> x + y)
```
Completes when both complete. If either is already complete, the combine runs immediately on the caller.

### `allOf` / `anyOf` — mass combinators
```java
CF<Void> all = CF.allOf(f1, f2, f3);
CF<Object> any = CF.anyOf(f1, f2, f3);
```
- `allOf` returns `Void`. **You must `join()` each future** to get results.
- `anyOf` returns `Object`; cast to expected type.
- **`allOf` fails fast**: if any future completes exceptionally, `allOf` completes exceptionally with the **first** exception. The rest are silently discarded unless you retain references.

### Exception handling — three tools

| Tool | Behavior | Changes result? |
|------|----------|-----------------|
| `exceptionally(fn)` | Called only on exception; returns fallback | Yes — replaces exception with value |
| `handle(fn)` | Called always; receives `(result, ex)` | Yes — can replace either |
| `whenComplete(fn)` | Called always; receives `(result, ex)` | **No** — original result/exception propagates |

The fact that `whenComplete` **preserves the original result** is critical — it's for logging/cleanup.

### Cancellation
`cf.cancel(true)` marks the CF as cancelled. Subsequent `join()` throws `CancellationException`. But **the underlying task keeps running** — `CompletableFuture` has no way to interrupt the worker. If you need to stop the work, you must coordinate with the `ExecutorService` yourself.

### Java 9+ additions you should NOT rely on in a "Java 8" review
- `orTimeout`, `completeOnTimeout`
- `failedFuture`
- `copy()`
- `delayedExecutor`
- `minimalCompletionStage`

Mention them only as "this didn't exist in 8."

### Deadlock trap
```java
ExecutorService pool = Executors.newFixedThreadPool(1);
CF<String> a = CF.supplyAsync(() -> "a", pool);
CF<String> b = a.thenCompose(x -> CF.supplyAsync(() -> x + "b", pool)); // deadlock
b.join(); // pool has 1 thread; inner supplyAsync waits for slot
```
Fix: use different executors, or size the pool to accommodate chained tasks.

---

## Step 13 — New `Map` API (deep)

All of these are **default methods**, added to `Map` in Java 8. `HashMap` inherits them; `ConcurrentHashMap` overrides them with atomic implementations. **When you need thread-safety, use `ConcurrentHashMap`** — the default methods on `HashMap` are not atomic.

### Semantics you must know

`computeIfAbsent`:
```java
map.computeIfAbsent(k, k -> makeValue());
```
- If key absent → calls `makeValue`, puts result, returns it.
- If **`makeValue` returns null** → no entry inserted; returns null. (Useful but easy to overlook.)
- If key present → does NOT call `makeValue`; returns current value.
- **Never call the same `computeIfAbsent` recursively on the same key** — `HashMap` will throw `ConcurrentModificationException` or infinite-loop.

`merge`:
```java
map.merge(k, 1, Integer::sum);
```
- If key absent → inserts value (`1`).
- If key present → replaces with `remapping(oldValue, newValue)`.
- If **new value is null** → removes the key.
- If **remapping returns null** → removes the key.

This makes `merge` the idiomatic **word-count** primitive and also a **remove-if-null** primitive:
```java
map.merge(k, v, (a, b) -> null);   // removes k regardless of whether it was present
```

`computeIfPresent`: only runs when key present and value non-null. If your mapping returns null → removes the key.

`compute`: runs the function regardless, but the function receives `(k, oldValue)` where `oldValue` is null if absent. Returning null removes the entry.

### `getOrDefault` — the trap
```java
map.getOrDefault(k, emptyList()).add(x);  // NO-OP if k is absent
```
The default is **evaluated and returned but not inserted**. If you want to mutate the default, use `computeIfAbsent`.

---

## Step 14 — Other Java 8 Features (deep)

### Repeating annotations
```java
@Repeatable(Schedules.class)
@interface Schedule { int day(); }
@interface Schedules { Schedule[] value(); }

@Schedule(day = 1) @Schedule(day = 15)
class C {}
```
Reflection:
```java
C.class.getAnnotationsByType(Schedule.class);   // both
C.class.getAnnotation(Schedules.class);         // container
```

### Type annotations (JSR 308)
`@Target(ElementType.TYPE_USE)` lets annotations appear on any **use** of a type:
```java
List<@NonNull String> names;
@NonNull String @NonNull [] arr;
```
Used by the Checker Framework, NullAway, etc. **Java 8 itself doesn't enforce these** — they need a static analyzer.

### `-parameters`
```java
Method m = ...;
m.getParameters()[0].getName();  // real name only if compiled with -parameters
```
Without `-parameters`, returns `arg0`. This matters for reflection-based frameworks (Jackson, Spring). **Always compile with `-parameters` in production.**

### Base64
```java
Base64.getEncoder();            // standard (+, /)
Base64.getUrlEncoder();         // URL-safe (-, _)
Base64.getMimeEncoder();        // MIME with line breaks
Base64.getEncoder().withoutPadding();
```
Prefer `getUrlEncoder()` for anything in URLs or JWT.

### `Comparator` enhancements
```java
Comparator.comparing(Person::getAge)
          .thenComparing(Person::getName)
          .thenComparing(Comparator.nullsLast(Comparator.naturalOrder()));
```
Note the **`comparing` needs a type witness** when using method refs on generics — a common compile-time annoyance:
```java
Comparator.comparing((Person p) -> p.getAge());  // sometimes needed
```

### `String.join` / `chars`
```java
String.join(",", list);
"abc".chars();          // IntStream of UTF-16 code units — NOT Unicode code points
"abc".codePoints();     // IntStream of code points — use for correct Unicode
```

### `Objects`
```java
Objects.requireNonNull(x, "x must be non-null");
Objects.isNull(x);      // NOT the same as "Optional.isEmpty" — do not use in predicates (Java 9 added Objects.requireNonNullElse)
```

### Nashorn
JSR-223 script engine. **Deprecated in Java 11, removed in Java 15.** Treat any use as legacy — migrate to GraalJS.

---

## Step 15 — Parallel Streams (deep)

### How splitting actually works
- `Spliterator.trySplit()` recursively splits the source until either:
    - `estimateSize()` is small (heuristic), or
    - `trySplit` returns null.
- For `ArrayList` / arrays: midpoint split — perfect.
- For `LinkedList`: split at midpoint requires **O(n) traversal** — parallel `LinkedList` stream is usually **slower** than sequential.
- For `HashSet`: split by buckets — decent.
- For `IntStream.range`: split by midpoint — excellent.
- For iterators / `Stream.iterate`: **split cannot be done efficiently** — parallel `iterate` is worse than sequential.

### `ForkJoinPool.commonPool()`
- Size: `Runtime.availableProcessors() - 1` (min 1).
- Override: `-Djava.util.concurrent.ForkJoinPool.common.parallelism=N`.
- Used by `parallelStream()` and `supplyAsync` (no executor).
- **Blocking tasks on the common pool stall everything else on the pool** — this is why `CompletableFuture` composition with blocking tasks is dangerous.

### Work-stealing
Each worker thread has a deque of tasks; idle threads steal from the **tail** of another thread's deque. This keeps splits balanced without centralized scheduling.

### Stateful ops in parallel
`distinct`, `sorted`, `limit`, `skip` all require a **barrier** — a phase where partial results merge before downstream processing continues. These **significantly reduce parallel speedup**. A pipeline that is `map → filter → sorted → collect` is effectively `map/filter parallel + sort barrier + collect`.

### `unordered()` — a legitimate optimization
If order doesn't matter to your downstream, call `.unordered()` **before** `distinct` or `limit` — enables the parallel implementation to use concurrent sets and non-ordered slicing, dramatically faster.

### When parallel **hurts** (production checklist)
| Situation | Why |
|-----------|-----|
| Small data (n < ~10,000) | Setup + fork overhead > work |
| `LinkedList`, `Stream.iterate`, I/O iterators | Splitting is O(n) |
| `sorted` in a tight pipeline | Barrier dominates |
| Blocking operations in a stage | Stall common pool |
| Shared mutable state in lambdas | Race conditions or contention |
| Latency-sensitive service | Common pool contention affects whole JVM |

### `parallel()` on an already-parallel stream
It's a **no-op** — the flag is already set. Calling `sequential()` after `parallel()` resets it. The **last call wins**; stream code that mixes them is a bug source.

### Custom ForkJoinPool trick (Java 8, unofficial)
```java
ForkJoinPool pool = new ForkJoinPool(16);
pool.submit(() -> list.parallelStream().map(...).collect(...)).join();
```
Works but is not officially supported until Java 10's `submit(Callable)` guarantees. **Prefer doing your own parallelism** with an explicit executor and `CompletableFuture` for production code.

---

## Step 16 — Consolidated Pitfalls

### Lambdas
- Capturing lambdas allocate per evaluation — don't assume "lambdas are free."
- `(Runnable & Serializable) () -> {}` — works but slow and bloated; avoid unless required.
- Exceptions inside lambda are wrapped in `RuntimeException` if the functional interface doesn't declare them.

### Functional interfaces
- `Function.identity()` returns a cached singleton — use it, don't write `x -> x`.
- Composing with `andThen` creates a new lambda per call — cache if called frequently.

### Method references
- Overload ambiguity breaks method refs silently — a lambda that names types disambiguates.
- Bound vs unbound receiver is the #1 source of confusion.

### Interfaces
- Adding an abstract method to an interface breaks implementors; add a **default** method instead.
- `Object` methods cannot be default — don't try.
- Default methods run **on the instance**, so they can access `this` — beware leaking `this` in constructors.

### Streams
- Streams are single-use; reuse throws `IllegalStateException`.
- `peek` is for debugging; not for side effects.
- `sorted` on infinite streams hangs / OOMs.
- `count()` after `filter` is O(n), not O(1).
- Primitive streams avoid boxing — use `mapToInt`/`IntStream` in numeric pipelines.

### Collectors
- `toMap` → NPE on null values; `IllegalStateException` on duplicate keys without merge.
- `groupingBy` → NPE on null keys; `HashMap` loses order unless you request `LinkedHashMap`.
- `partitioningBy` → always both keys; predicate can't return null.
- Custom collector's combiner must **mutate and return** the accumulator, not allocate per combine.

### `Optional`
- `orElse(expensive())` is eager — use `orElseGet`.
- Never `get()` without `isPresent()`.
- Don't use as a field, parameter, or DTO field.
- Use `OptionalInt`/`OptionalLong`/`OptionalDouble` in numeric pipelines.

### `java.time`
- Every `plus`/`minus` returns a new instance — assign or discard nothing.
- `yyyy` in patterns means week-based year; use `uuuu` for calendar year.
- `Duration` is time; `Period` is calendar — they're not interchangeable.
- DST gaps/overlaps are adjusted silently — validate if correctness matters.

### `CompletableFuture`
- Blocking on `join()`/`get()` defeats the async model.
- Don't run blocking I/O on the common pool.
- `thenApply` vs `thenCompose`: if the function returns a future, use `thenCompose`.
- `allOf` doesn't propagate results — `join` each.
- `allOf` fails fast on the first exception — retain references to individual futures for other errors.
- `cancel` doesn't interrupt the worker.
- Deadlock: single-thread executor + chained `supplyAsync` on the same executor.

### `Map` default methods
- `getOrDefault` does not insert — do not mutate the returned default.
- `computeIfAbsent` treats null return as "no insertion."
- `merge` with null new value removes the key — useful, dangerous if accidental.
- `HashMap` default methods are not thread-safe; use `ConcurrentHashMap`.

### Parallel streams
- Verify with `-Djava.util.concurrent.ForkJoinPool.common.parallelism`.
- Measure — sequential is often faster.
- `LinkedList`, `Stream.iterate`, I/O iterators do not split efficiently.
- `unordered()` unlocks optimizations for `distinct`/`limit`.

---

## Step 17 — Mastery Checklist

After all of this, you should be able to answer, without looking:

### Lambdas & functional interfaces
- [ ] What happens at bootstrap, first invocation, and steady state?
- [ ] When does a lambda allocate, when might it be cached?
- [ ] What is the "instantiated method type" and why does it matter?
- [ ] List SAM interfaces + when to use primitive specializations.
- [ ] Explain `andThen` vs `compose`, `and` vs `or` short-circuiting.

### Method references
- [ ] Bound vs unbound receiver.
- [ ] Why `String::substring` needs disambiguation.
- [ ] How array constructor refs work.

### Interfaces
- [ ] Diamond resolution rules (3 rules).
- [ ] Why `Object` methods can't be default.
- [ ] Binary compatibility of default method additions.

### Streams
- [ ] Sink chain + push model.
- [ ] Spliterator characteristics and how streams use them.
- [ ] Why streams are single-use.
- [ ] Which ops are stateful and their memory implications.
- [ ] Short-circuiting terminals and their propagation.

### Collectors
- [ ] The five `Collector` methods and `Characteristics`.
- [ ] `toMap` null/duplicate behavior.
- [ ] `groupingBy` downstream, nesting, ordering.
- [ ] Write a custom collector with `Collector.of`.
- [ ] When `IDENTITY_FINISH` applies.

### Optional
- [ ] Value-based class implications.
- [ ] `orElse` vs `orElseGet` — why it matters.
- [ ] All anti-patterns.

### `java.time`
- [ ] Internal representation of `LocalDate`, `Instant`, `Duration`, `Period`.
- [ ] DST handling and gap/overlap.
- [ ] `yyyy` vs `uuuu`.
- [ ] Legacy bridge.

### `CompletableFuture`
- [ ] Internal state machine + completion propagation.
- [ ] `thenApply` vs `thenApplyAsync` vs `thenCompose`.
- [ ] `allOf` fail-fast behavior and result gathering.
- [ ] `exceptionally` vs `handle` vs `whenComplete`.
- [ ] Cancellation semantics and deadlock scenarios.

### Parallel streams
- [ ] Splitting behavior per source type.
- [ ] When parallel is slower.
- [ ] Common-pool contention traps.

### Misc
- [ ] New `Map` default methods and their null semantics.
- [ ] Type annotations and `-parameters`.
- [ ] Base64 variants.
- [ ] `Comparator.comparing` composition.

---

If you want, I can now turn this into:
- **Flashcards** (Q on front, deep A on back), grouped by step
- A **coding quiz** with 30 problems covering every step (with expected output)
- **Interview-style mock questions** with grading rubrics

Just tell me which format and I'll produce it.



<!-- SOURCE: 5.md -->
# File: 5.md

# File: /pragraming/javaCore/java8/5.md

# Java 8 Core — Coding Quiz (30 Problems with Expected Output)

Each problem is labeled with the step it tests. **Cover the "Expected Output" section, predict the answer, then check.** For compile errors, the expected output is `COMPILE ERROR: <message fragment>`.

---

## Problem 1 — Step 2 (Lambdas: effectively final)

```java
List<Runnable> tasks = new ArrayList<>();
for (int i = 0; i < 3; i++) {
    final int x = i;
    tasks.add(() -> System.out.print(x));
}
tasks.forEach(Runnable::run);
```

**Expected output:**
```
012
```
**Why:** Each iteration creates a fresh `x`; the lambda captures that iteration's copy.

---

## Problem 2 — Step 2 (Lambdas: capture trap)

```java
int counter = 0;
List<Integer> list = Arrays.asList(1, 2, 3);
list.forEach(n -> { counter += n; });
System.out.println(counter);
```

**Expected output:**
```
COMPILE ERROR: local variables referenced from a lambda expression must be final or effectively final
```

**Why:** `counter` is reassigned inside the lambda, making it non-effectively-final. The fix is `AtomicInteger` or an array wrapper.

---

## Problem 3 — Step 3 (Functional interface: compose vs andThen)

```java
Function<Integer, Integer> inc = x -> x + 1;
Function<Integer, Integer> dbl = x -> x * 2;
System.out.println(inc.andThen(dbl).apply(3));
System.out.println(inc.compose(dbl).apply(3));
```

**Expected output:**
```
8
7
```

**Why:** `andThen` is `g(f(x))` = 2×(3+1)=8. `compose` is `f(g(x))` = (3×2)+1=7.

---

## Problem 4 — Step 3 (Predicate short-circuit)

```java
AtomicInteger calls = new AtomicInteger();
Predicate<String> a = s -> { calls.incrementAndGet(); return false; };
Predicate<String> b = s -> { calls.incrementAndGet(); return true; };
a.and(b).test("x");
System.out.println(calls.get());
```

**Expected output:**
```
1
```

**Why:** `and` short-circuits — once `a` returns `false`, `b` never runs.

---

## Problem 5 — Step 4 (Method refs: bound vs unbound)

```java
String prefix = "Hello, ";
Function<String, String> bound   = prefix::concat;
Function<String, String> unbound = String::toUpperCase;
System.out.println(bound.apply("World"));
System.out.println(unbound.apply("World"));
```

**Expected output:**
```
Hello, World
WORLD
```

**Why:** Bound ref captures `prefix` as receiver; unbound ref uses its single argument as receiver.

---

## Problem 6 — Step 4 (Method refs: static & constructor)

```java
Supplier<ArrayList<String>> factory = ArrayList::new;
Function<String, Integer> parser = Integer::parseInt;
System.out.println(factory.get().isEmpty());
System.out.println(parser.apply("42") + 8);
```

**Expected output:**
```
true
50
```

**Why:** Constructor refs become suppliers; static refs map 1:1 to `Function.apply`.

---

## Problem 7 — Step 5 (Default methods: diamond)

```java
interface A { default String name() { return "A"; } }
interface B extends A { default String name() { return "B"; } }
class C implements A, B {}
System.out.println(new C().name());
```

**Expected output:**
```
B
```

**Why:** Rule 2 — most specific interface wins (`B` extends `A`).

---

## Problem 8 — Step 5 (Default methods: Object methods forbidden)

```java
interface X {
    default boolean equals(Object o) { return true; }
}
```

**Expected output:**
```
COMPILE ERROR: default method equals in interface X overrides a member of java.lang.Object
```

**Why:** JLS 9.4.1 — you cannot default `equals`, `hashCode`, or `toString`.

---

## Problem 9 — Step 6 (Streams: laziness)

```java
Stream.of("a", "b", "c")
      .map(s -> { System.out.print("[" + s + "]"); return s; })
      .filter(s -> s.equals("b"));
System.out.println("done");
```

**Expected output:**
```
done
```

**Why:** No terminal operation → the intermediate ops never execute.

---

## Problem 10 — Step 7 (Streams: short-circuit)

```java
Stream.iterate(1, n -> n + 1)
      .filter(n -> n % 2 == 0)
      .findFirst()
      .ifPresent(System.out::println);
```

**Expected output:**
```
2
```

**Why:** `findFirst` short-circuits as soon as the first even number (2) appears.

---

## Problem 11 — Step 7 (Streams: distinct + stable sort)

```java
String out = Stream.of("bb", "a", "ccc", "dd", "a")
    .distinct()
    .sorted(Comparator.comparing(String::length))
    .collect(Collectors.joining(","));
System.out.println(out);
```

**Expected output:**
```
a,bb,dd,ccc
```

**Why:** `distinct` → `bb, a, ccc, dd`. Stable sort by length → `a(1), bb(2), dd(2), ccc(3)`. `sorted()` is stable for reference types.

---

## Problem 12 — Step 8 (Streams: filter breaks SIZED)

```java
long count = Stream.iterate(1, n -> n + 1)
    .limit(1_000_000)
    .filter(n -> n % 2 == 0)
    .count();
System.out.println(count);
```

**Expected output:**
```
500000
```

**Why:** `limit` preserves `SIZED`, but `filter` breaks it, so `count()` traverses (O(n)). The answer itself is 500,000 even numbers in `[1, 1_000_000]`.

---

## Problem 13 — Step 9 (Collectors: toMap with merge)

```java
List<String> words = Arrays.asList("a", "bb", "cc", "ddd");
Map<Integer, String> m = words.stream()
    .collect(Collectors.toMap(
        String::length, w -> w, String::concat, TreeMap::new));
System.out.println(m);
```

**Expected output:**
```
{1=a, 2=bbcc, 3=ddd}
```

**Why:** `TreeMap` supplier guarantees ordered printing. Merge function concatenates on collision.

---

## Problem 14 — Step 9 (Collectors: groupingBy + counting)

```java
List<String> words = Arrays.asList("a", "bb", "cc", "ddd", "eeee");
words.stream()
    .collect(Collectors.groupingBy(String::length, TreeMap::new, Collectors.counting()))
    .forEach((k, v) -> System.out.println(k + "=" + v));
```

**Expected output:**
```
1=1
2=2
3=1
4=1
```

**Why:** `TreeMap` supplier enforces ascending key order.

---

## Problem 15 — Step 9 (Collectors: partitioningBy)

```java
List<Integer> nums = Arrays.asList(1, 2, 3, 4, 5, 6);
Map<Boolean, List<Integer>> parts = nums.stream()
    .collect(Collectors.partitioningBy(n -> n % 2 == 0));
System.out.println(parts.get(true));
System.out.println(parts.get(false));
```

**Expected output:**
```
[2, 4, 6]
[1, 3, 5]
```

**Why:** `partitioningBy` always returns both keys; `true` = matching predicate.

---

## Problem 16 — Step 10 (Optional: orElse vs orElseGet)

```java
AtomicInteger calls = new AtomicInteger();
Optional<String> present = Optional.of("x");
Optional<String> empty   = Optional.empty();

present.orElse(getDefault(calls));           // A
present.orElseGet(() -> getDefault(calls));  // B
empty.orElse(getDefault(calls));             // C
empty.orElseGet(() -> getDefault(calls));    // D
System.out.println(calls.get());

// helper:
static String getDefault(AtomicInteger c) { c.incrementAndGet(); return "d"; }
```

**Expected output:**
```
3
```

**Why:** `orElse` is **eager** → evaluated even when present (A and C each +1). `orElseGet` is **lazy** → only runs when empty (B skipped, D runs) → total 3.

---

## Problem 17 — Step 10 (Optional: filter + map chain)

```java
Optional<String> maybe = Optional.of("42");
Optional<Integer> result = maybe
    .filter(s -> !s.isEmpty())
    .map(Integer::parseInt);
System.out.println(result);
```

**Expected output:**
```
Optional[42]
```

**Why:** `Optional.map` wraps the result unless the chain is empty at any point.

---

## Problem 18 — Step 11 (java.time: immutability + month adjustment)

```java
LocalDate d = LocalDate.of(2024, 1, 31);
LocalDate next = d.plusMonths(1);
System.out.println(d);
System.out.println(next);
```

**Expected output:**
```
2024-01-31
2024-02-29
```

**Why:** `plusMonths(1)` on Jan 31 adjusts to the last valid day of February. 2024 is a leap year → Feb 29. The original `d` is unchanged.

---

## Problem 19 — Step 11 (Duration vs Period)

```java
System.out.println(Duration.ofDays(1).toHours());
System.out.println(Period.ofMonths(1).getMonths());
```

**Expected output:**
```
24
1
```

**Why:** `Duration` is fixed time (1 day = 24 hours). `Period` is calendar units (1 month is not a fixed number of hours).

---

## Problem 20 — Step 12 (CompletableFuture: thenApply vs thenCompose)

```java
CompletableFuture<String> cf = CompletableFuture.completedFuture("hello");
CompletableFuture<Integer> a = cf.thenApply(String::length);
CompletableFuture<Integer> b = cf.thenCompose(s -> CompletableFuture.completedFuture(s.length()));
System.out.println(a.join());
System.out.println(b.join());
```

**Expected output:**
```
5
5
```

**Why:** Both produce the same result here; `thenApply` returns a plain `U`, `thenCompose` flattens `CompletableFuture<U>` (avoiding `CompletableFuture<CompletableFuture<U>>`).

---

## Problem 21 — Step 12 (CompletableFuture: exceptionally)

```java
CompletableFuture<String> cf = CompletableFuture
    .supplyAsync(() -> { throw new IllegalStateException("boom"); })
    .exceptionally(ex -> "recovered");
System.out.println(cf.join());
```

**Expected output:**
```
recovered
```

**Why:** `exceptionally` converts a failed stage into a successful one with a fallback value.

---

## Problem 22 — Step 13 (Map API: merge for word count)

```java
List<String> words = Arrays.asList("a", "b", "a", "c", "b", "a");
Map<String, Integer> freq = new TreeMap<>();
words.forEach(w -> freq.merge(w, 1, Integer::sum));
System.out.println(freq);
```

**Expected output:**
```
{a=3, b=2, c=1}
```

**Why:** `merge` inserts `1` if absent, otherwise remaps with `Integer::sum`. `TreeMap` gives sorted output.

---

## Problem 23 — Step 13 (Map API: getOrDefault vs computeIfAbsent)

```java
Map<String, List<Integer>> m = new HashMap<>();
m.getOrDefault("k", new ArrayList<>()).add(1);
System.out.println(m);

m.computeIfAbsent("k", k -> new ArrayList<>()).add(1);
System.out.println(m);
```

**Expected output:**
```
{}
{k=[1]}
```

**Why:** `getOrDefault` returns the default but does **not** insert it — the `.add(1)` mutates a throwaway list. `computeIfAbsent` inserts the new list and returns it, so `.add(1)` sticks.

---

## Problem 24 — Step 14 (Comparator composition)

```java
List<String> list = new ArrayList<>(Arrays.asList("bb", "a", "dd", "c"));
list.sort(Comparator.comparing(String::length)
                    .thenComparing(Comparator.naturalOrder()));
System.out.println(list);
```

**Expected output:**
```
[a, c, bb, dd]
```

**Why:** Sort by length ascending, tie-break lexicographically. Lengths: a=1, c=1, bb=2, dd=2.

---

## Problem 25 — Step 14 (String.chars)

```java
System.out.println(String.join("-", "a", "b", "c"));
System.out.println("abc".chars().sum());
```

**Expected output:**
```
a-b-c
294
```

**Why:** `'a'=97, 'b'=98, 'c'=99` → 97+98+99 = 294. Note: `chars()` returns **UTF-16 code units**, not Unicode code points — use `codePoints()` for correctness with non-BMP characters.

---

## Problem 26 — Step 15 (Parallel stream: unordered + count)

```java
List<Integer> list = IntStream.rangeClosed(1, 10).boxed().collect(Collectors.toList());
long count = list.parallelStream()
                 .unordered()
                 .filter(n -> n % 2 == 0)
                 .count();
System.out.println(count);
```

**Expected output:**
```
5
```

**Why:** Evens in 1..10 = {2, 4, 6, 8, 10} → count 5. `unordered()` lets the parallel pipeline skip order-preservation work.

---

## Problem 27 — Step 16 (Pitfalls: peek is skipped by SIZED count)

```java
long n = Stream.of(1, 2, 3)
               .peek(x -> System.out.print(x + " "))
               .count();
System.out.print("|count=" + n);
```

**Expected output (Java 8):**
```
|count=3
```

**Why:** `Stream.of` is `SIZED`, and `peek` preserves `SIZED`. In **Java 8**, `count()` short-circuits via `getExactSizeIfKnown()` — `peek` never runs. ⚠️ **Behavior changed in Java 9+**: `peek` now always executes (JDK-8063150). This is a classic version-sensitive trap.

---

## Problem 28 — Step 16 (Pitfalls: toMap NPE on null values)

```java
try {
    Map<Integer, String> m = Stream.of("a", "bb").collect(
        Collectors.toMap(String::length, s -> s.equals("bb") ? null : s));
    System.out.println(m);
} catch (NullPointerException e) {
    System.out.println("NPE");
}
```

**Expected output:**
```
NPE
```

**Why:** `Collectors.toMap` calls `Objects.requireNonNull` on the value function's result — null values always throw. Filter, use `Optional`, or use a manual `forEach`+`put`.

---

## Problem 29 — Step 16 (Pitfalls: stream reuse)

```java
Stream<String> s = Stream.of("a", "b");
s.count();
try {
    s.count();
} catch (IllegalStateException e) {
    System.out.println("ISE");
}
```

**Expected output:**
```
ISE
```

**Why:** Streams are **single-use**. After any terminal operation, the pipeline is marked `linkedOrConsumed`.

---

## Problem 30 — Step 9 + 8 (Comprehensive pipeline)

```java
class Emp {
    final String dept, name; final int salary;
    Emp(String d, String n, int s) { dept = d; name = n; salary = s; }
}

List<Emp> emps = Arrays.asList(
    new Emp("Eng",   "Alice", 100),
    new Emp("Eng",   "Bob",   120),
    new Emp("Sales", "Carol",  90),
    new Emp("Sales", "Dave",  110),
    new Emp("Eng",   "Eve",   130)
);

emps.stream()
    .collect(Collectors.groupingBy(
        e -> e.dept,
        TreeMap::new,
        Collectors.maxBy(Comparator.comparingInt(e -> e.salary))
    ))
    .forEach((k, v) -> System.out.println(k + "=" + v.get().name));
```

**Expected output:**
```
Eng=Eve
Sales=Dave
```

**Why:** `groupingBy` with `TreeMap` enforces alphabetical dept order; downstream `maxBy` returns `Optional<Emp>`. Highest salary per group: Eng→Eve (130), Sales→Dave (110).

---

## Score Key

| Range | Level |
|-------|-------|
| 28–30 | Java 8 expert — ready for senior-level interviews |
| 24–27 | Solid — review the misses and specific step |
| 18–23 | Intermediate — re-read Steps 9, 12, and 16 |
| < 18 | Foundational gaps — go back through the deep-dive steps |

---

## What each problem tests (by step)

| Problem | Step | Topic |
|---------|------|-------|
| 1 | 2 | Lambda capture semantics |
| 2 | 2 | Effectively final rule |
| 3 | 3 | `Function` composition |
| 4 | 3 | `Predicate` short-circuit |
| 5 | 4 | Bound vs unbound method refs |
| 6 | 4 | Static / constructor method refs |
| 7 | 5 | Diamond resolution (most-specific wins) |
| 8 | 5 | Object methods cannot be default |
| 9 | 6 | Stream laziness |
| 10 | 7 | Short-circuiting terminal |
| 11 | 7 | `distinct` + stable `sorted` |
| 12 | 8 | `count()` + SIZED optimization |
| 13 | 9 | `toMap` merge + supplier |
| 14 | 9 | `groupingBy` + downstream + ordering |
| 15 | 9 | `partitioningBy` |
| 16 | 10 | `orElse` vs `orElseGet` |
| 17 | 10 | `Optional` chaining |
| 18 | 11 | `java.time` immutability + month adjust |
| 19 | 11 | `Duration` vs `Period` |
| 20 | 12 | `thenApply` vs `thenCompose` |
| 21 | 12 | `exceptionally` recovery |
| 22 | 13 | `Map.merge` word count |
| 23 | 13 | `getOrDefault` vs `computeIfAbsent` |
| 24 | 14 | `Comparator` composition |
| 25 | 14 | `String.join` + `chars` (code units) |
| 26 | 15 | Parallel + `unordered` |
| 27 | 16 | `peek` + SIZED `count()` (version-sensitive) |
| 28 | 16 | `toMap` NPE on null |
| 29 | 16 | Stream reuse |
| 30 | 8+9 | End-to-end pipeline |

---

If you want, I can now produce:
- **A companion "explain-what-happens" quiz** (no code; describe runtime behavior — tests JVM knowledge)
- **A timed mock interview set** (10 hard problems, rubric-graded)
- **A debugging exercise set** (each snippet has a bug; find and fix)

Just pick the format.



<!-- SOURCE: interView.r400.md -->
# File: interView.r400.md

# File: /pragraming/javaCore/java8/interView.r400.md

<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

در ادامه، مجموعه‌ای جامع و طبقه‌بندی‌شده از سوالات مربوط به **جاوا ۸** برای آمادگی مصاحبه‌های فنی گردآوری شده است. این سوالات از منابع معتبر بین‌المللی و فارسی استخراج شده‌اند تا تمام جنبه‌های مهم این نسخه را پوشش دهند.

### 📌 دسته‌بندی کلی سوالات

سوالات در دسته‌های زیر سازمان‌دهی شده‌اند تا مطالعه و مرور آن‌ها آسان‌تر باشد:

- **ویژگی‌های کلی جاوا ۸**
- **عبارات لامبدا (Lambda Expressions)**
- **اینترفیس‌های تابعی (Functional Interfaces)**
- **ارجاع به متد (Method References)**
- **Stream API**
- **کلاس Optional**
- **متدهای پیش‌فرض و استاتیک در اینترفیس‌ها**
- **API تاریخ و زمان جدید (java.time)**
- **CompletableFuture**
- **سوالات کدنویسی و سناریومحور**

---

### 📝 سوالات به تفکیک موضوع

#### ۱. ویژگی‌های کلی جاوا ۸

1.  **مهم‌ترین ویژگی‌های جدید معرفی‌شده در جاوا ۸ کدام‌اند؟**
    ویژگی‌های کلیدی عبارتند از: عبارات لامبدا، اینترفیس‌های تابعی، ارجاع به متد، Stream API، کلاس Optional، متدهای پیش‌فرض و استاتیک در اینترفیس‌ها، و API جدید تاریخ و زمان (java.time).

2.  **چرا باید از کلاس Optional استفاده کرد؟**
    Optional یک کلاس ظرف (Wrapper) است که برای نشان دادن وجود یا عدم وجود یک مقدار طراحی شده است. هدف اصلی آن جلوگیری از `NullPointerException` و حذف کدهای تکراری بررسی `null` است.

3.  **تفاوت بین Collection و Stream چیست؟**
    Collection یک ساختار داده در حافظه است که تمام عناصر را ذخیره می‌کند و قابل پیمایش مکرر است. Stream یک ترتیب از عناصر است که از یک منبع (مثل Collection) ایجاد می‌شود، **تنبل (Lazy)** است و برای عملیات محاسباتی طراحی شده است. Stream قابل استفاده مجدد نیست و پس از یک بار مصرف، باید Stream جدیدی ایجاد کرد.

4.  **مزایای استفاده از جاوا ۸ چیست؟**
    ایجاد کدهای مختصرتر و خواناتر، قابلیت استفاده مجدد بالاتر، پشتیبانی از برنامه‌نویسی تابعی، و بهبود کارایی در پردازش مجموعه‌ها (به‌ویژه با Stream های موازی).

5.  **جاوا ۸ از کدام پارادایم‌های برنامه‌نویسی پشتیبانی می‌کند؟**
    جاوا ۸ هم از برنامه‌نویسی شی‌گرا (OOP) و هم از برنامه‌نویسی تابعی (Functional Programming) پشتیبانی می‌کند.

---

#### ۲. عبارات لامبدا (Lambda Expressions)

6.  **عبارت لامبدا چیست؟**
    یک روش کوتاه برای نوشتن یک تابع بی‌نام (Anonymous Function) است که از سه بخش تشکیل شده: لیست پارامترها، فلش (`->`) و بدنه. لامبدا به شما اجازه می‌دهد **رفتار (Behavior)** را به عنوان داده پاس دهید.

7.  **سه بخش اصلی یک عبارت لامبدا کدام‌اند؟**
    پارامترها، عملگر فلش (`->`) و بدنه (Body).

8.  **متغیرهای خارجی که در یک عبارت لامبدا استفاده می‌شوند، چه محدودیتی دارند؟**
    لامبدا فقط می‌تواند به متغیرهای محلی که **`final`** یا **به‌طور مؤثر `final` (Effectively Final)** هستند دسترسی داشته باشد. یعنی متغیری که یک بار مقدار گرفته و دیگر تغییر نکرده باشد.

9.  **چرا لامبداها باید بدون حالت (Stateless) باشند؟**
    لامبداها برای اجرای موازی و ایمن در محیط‌های چندرشته‌ای طراحی شده‌اند. اگر لامبدا حالت (State) داشته باشد (یعنی متغیرهای خارجی را تغییر دهد)، ممکن است در اجرای موازی با مشکل ناسازگاری داده‌ها مواجه شود. بنابراین، لامبداها نباید هیچ حالتی را تغییر دهند.

10. **چگونه می‌توان یک لیست از رشته‌ها را با استفاده از لامبدا مرتب کرد؟**
    می‌توان از متد `sort` در لیست و یک `Comparator` لامبدا استفاده کرد:
    ```java
    list.sort((s1, s2) -> s1.compareTo(s2));
    ```
    یا حتی ساده‌تر:
    ```java
    list.sort(String::compareTo);
    ```.

---

#### ۳. اینترفیس‌های تابعی (Functional Interfaces)

11. **اینترفیس تابعی چیست؟**
    اینترفیسی است که **دقیقاً یک متد انتزاعی (Abstract Method)** دارد. این ویژگی باعث می‌شود بتوان آن را با یک عبارت لامبدا پیاده‌سازی کرد. اینترفیس تابعی می‌تواند علاوه بر آن، متدهای پیش‌فرض (Default) و استاتیک نیز داشته باشد.

12. **آیا استفاده از حاشیه‌نویسی `@FunctionalInterface` الزامی است؟**
    خیر، الزامی نیست. این حاشیه‌نویسی فقط برای مستندسازی و اطمینان از اینکه کامپایلر قانون "یک متد انتزاعی" را بررسی کند، مفید است.

13. **چند نمونه از اینترفیس‌های تابعی داخلی در `java.util.function` را نام ببرید.**
    - `Predicate<T>`: متد `test`، ورودی `T` و خروجی `boolean` (برای فیلتر کردن).
    - `Function<T,R>`: متد `apply`، ورودی `T` و خروجی `R` (برای تبدیل).
    - `Consumer<T>`: متد `accept`، ورودی `T` و خروجی `void` (برای مصرف).
    - `Supplier<T>`: متد `get`، بدون ورودی و خروجی `T` (برای تولید مقدار).
    - `BiFunction<T,U,R>`: ورودی `T` و `U`، خروجی `R`.

14. **تفاوت بین `Function` و `Predicate` چیست؟**
    `Function<T,R>` یک ورودی می‌گیرد و یک خروجی تولید می‌کند (تبدیل). `Predicate<T>` یک ورودی می‌گیرد و یک مقدار `boolean` برمی‌گرداند (آزمون شرط).

15. **آیا یک اینترفیس تابعی می‌تواند اینترفیس دیگری را گسترش دهد (Extend) دهد؟**
    بله، به شرطی که مجموع متدهای انتزاعی آن (شامل متدهای اینترفیس والد) همچنان دقیقاً یک عدد باشد.

---

#### ۴. ارجاع به متد (Method References)

16. **ارجاع به متد چیست و چه ارتباطی با لامبدا دارد؟**
    ارجاع به متد یک روش مختصرتر برای نوشتن لامبداهایی است که فقط یک متد موجود را فراخوانی می‌کنند. این ویژگی **شکر نحوی (Syntactic Sugar)** است و کد را خواناتر می‌کند. به عنوان مثال، `(o) -> o.toString()` به `Object::toString` تبدیل می‌شود.

17. **انواع مختلف ارجاع به متد کدام‌اند؟**
    - **ارجاع به متد استاتیک**: `String::valueOf`
    - **ارجاع به متد نمونه (Instance Method) یک شیء خاص**: `str::toString`
    - **ارجاع به متد نمونه یک شیء دلخواه از یک نوع خاص**: `String::toString`
    - **ارجاع به سازنده**: `String::new`.

18. **عبارت `String::valueOf` چه معنایی دارد؟**
    این یک ارجاع به متد استاتیک `valueOf` از کلاس `String` است.

---

#### ۵. Stream API

19. **Stream API چیست و چرا به آن نیاز داریم؟**
    Stream API یک کلاس تکرارگر (Iterator) ویژه است که امکان پردازش اعلانی (Declarative) مجموعه‌ها را به سبک تابعی فراهم می‌کند. این API کد را خواناتر کرده و امکان استفاده از پردازش موازی را بدون نوشتن کدهای پیچیده چندرشته‌ای می‌دهد.

20. **تفاوت بین عملیات‌های Intermediate و Terminal در Stream چیست؟**
    - **Intermediate (میانی)**: عملیاتی مانند `filter`، `map`، `sorted` که یک Stream جدید برمی‌گردانند و **تنبل (Lazy)** هستند (تا زمانی که یک عملیات Terminal فراخوانی نشود، اجرا نمی‌شوند).
    - **Terminal (پایانی)**: عملیاتی مانند `collect`، `forEach`، `reduce` که Stream را مصرف کرده و یک نتیجه نهایی تولید می‌کنند (یا یک عارضه جانبی ایجاد می‌کنند).

21. **چرا Stream ها قابل استفاده مجدد (Reusable) نیستند؟**
    Stream یک جریان داده یک‌بار مصرف است. پس از فراخوانی یک عملیات Terminal، Stream مصرف شده و بسته می‌شود. برای انجام عملیات جدید، باید یک Stream جدید از منبع اصلی ایجاد کنید.

22. **تفاوت بین `map` و `flatMap` چیست؟**
    - `map`: هر عنصر را به یک عنصر جدید تبدیل می‌کند (یک به یک).
    - `flatMap`: هر عنصر را به یک Stream تبدیل کرده و سپس همه Stream های حاصل را در یک Stream واحد ادغام (Flatten) می‌کند (یک به چند).

23. **تفاوت بین `findFirst()` و `findAny()` چیست؟**
    هر دو یک عنصر از Stream برمی‌گردانند. `findFirst()` اولین عنصر را برمی‌گرداند، اما `findAny()` در Stream های موازی می‌تواند هر عنصری را برگرداند و برای عملکرد بهتر طراحی شده است.

24. **تفاوت بین `anyMatch`، `allMatch` و `noneMatch` چیست؟**
    - `anyMatch`: آیا **حداقل یک** عنصر با شرط مطابقت دارد؟ (boolean)
    - `allMatch`: آیا **همه** عناصر با شرط مطابقت دارند؟ (boolean)
    - `noneMatch`: آیا **هیچ** عنصری با شرط مطابقت ندارد؟ (boolean).

25. **کاربرد `Collectors` در Stream چیست؟**
    `Collectors` مجموعه‌ای از پیاده‌سازی‌های `Collector` است که برای جمع‌آوری عناصر یک Stream در یک ساختار داده (مانند `List`، `Set`، `Map`) یا انجام عملیات خلاصه‌سازی (مانند `groupingBy`، `partitioningBy`، `joining`) استفاده می‌شود.

26. **تفاوت بین Stream معمولی و Parallel Stream چیست؟**
    Stream معمولی به صورت تک‌رشته‌ای (Sequential) اجرا می‌شود. Parallel Stream از چندین رشته (Thread) برای پردازش همزمان عناصر استفاده می‌کند. برای مجموعه‌های بزرگ و عملیات‌های سنگین که به‌راحتی قابل موازی‌سازی هستند، مناسب است، اما برای مجموعه‌های کوچک ممکن است سربار (Overhead) ایجاد کند.

27. **چگونه Stream ها به صورت داخلی کار می‌کنند؟ (مفهوم Spliterator)**
    Stream ها از `Spliterator` برای پیمایش و تقسیم‌بندی عناصر استفاده می‌کنند. `Spliterator` مخفف "Splitable Iterator" است و برای پشتیبانی از پردازش موازی طراحی شده است.

---

#### ۶. کلاس Optional

28. **چگونه یک شیء Optional ایجاد می‌کنید؟**
    - `Optional.of(value)`: برای مقادیر غیر `null`.
    - `Optional.ofNullable(value)`: برای مقادیری که ممکن است `null` باشند.
    - `Optional.empty()`: برای نشان دادن عدم وجود مقدار.

29. **تفاوت بین `Optional.orElse()` و `Optional.orElseGet()` چیست؟**
    - `orElse(T other)`: مقدار پیش‌فرض `other` را **همیشه** ارزیابی می‌کند (حتی اگر Optional حاوی مقدار باشد).
    - `orElseGet(Supplier<? extends T> supplier)`: تابع `supplier` را **فقط در صورتی که Optional خالی باشد** فراخوانی می‌کند. این باعث **ارزیابی تنبل (Lazy Evaluation)** می‌شود و در صورت پرهزینه بودن تولید مقدار پیش‌فرض، کارآمدتر است.

30. **آیا استفاده از Optional به عنوان پارامتر متد توصیه می‌شود؟**
    خیر، به طور کلی توصیه نمی‌شود. Optional برای **نوع بازگشتی (Return Type)** متدهایی طراحی شده است که ممکن است مقدار نداشته باشند. استفاده از آن به عنوان پارامتر می‌تواند کد را پیچیده‌تر کند و در برخی موارد ناخواسته باعث ایجاد Optional های تودرتو شود.

---

#### ۷. متدهای پیش‌فرض و استاتیک در اینترفیس‌ها

31. **متد پیش‌فرض (Default Method) در اینترفیس چیست؟**
    یک متد در اینترفیس است که **پیاده‌سازی (بدنه)** دارد و با کلمه کلیدی `default` مشخص می‌شود. این ویژگی برای افزودن متدهای جدید به اینترفیس‌های موجود بدون شکستن کدهای قدیمی طراحی شده است (سازگاری عقب‌رو).

32. **آیا می‌توان در اینترفیس متد استاتیک تعریف کرد؟**
    بله، از جاوا ۸ به بعد می‌توان در اینترفیس‌ها متدهای استاتیک با بدنه تعریف کرد. این متدها به شیء نمونه (Instance) وابسته نیستند و با نام اینترفیس فراخوانی می‌شوند.

33. **اگر دو اینترفیس متد پیش‌فرض یکسانی داشته باشند و یک کلاس هر دو را پیاده‌سازی کند، چه اتفاقی می‌افتد؟**
    کامپایلر خطا می‌دهد و کلاس باید متد پیش‌فرض را **بازنویسی (Override)** کند و مشخص کند کدام پیاده‌سازی را می‌خواهد (یا پیاده‌سازی جدیدی ارائه دهد).

---

#### ۸. API تاریخ و زمان جدید (java.time)

34. **چرا API تاریخ و زمان جدید (java.time) معرفی شد؟**
    API قدیمی (`java.util.Date` و `Calendar`) دارای مشکلاتی مانند نبود امنیت رشته‌ای (Thread-Safety)، طراحی ضعیف و پیچیدگی در کار با مناطق زمانی بود. API جدید **تغییرناپذیر (Immutable)** و **امن برای رشته‌ها (Thread-Safe)** است و از الگوی طراحی Builder برای ایجاد تاریخ و زمان استفاده می‌کند.

35. **کلاس‌های اصلی در `java.time` کدام‌اند؟**
    - `LocalDate`: تاریخ بدون زمان و منطقه زمانی.
    - `LocalTime`: زمان بدون تاریخ و منطقه زمانی.
    - `LocalDateTime`: تاریخ و زمان بدون منطقه زمانی.
    - `ZonedDateTime`: تاریخ و زمان با منطقه زمانی.
    - `Instant`: یک نقطه در زمان (Timestamp).
    - `Duration` و `Period`: برای نمایش مدت زمان.

---

#### ۹. CompletableFuture

36. **CompletableFuture چیست و چه مزیتی دارد؟**
    یک پیاده‌سازی از `Future` است که برنامه‌نویسی ناهمزمان (Asynchronous) و غیرمسدودکننده (Non-Blocking) را با سبک تابعی امکان‌پذیر می‌کند. این کلاس از زنجیره‌سازی (Chaining) عملیات‌های مختلف مانند `thenApply`، `thenAccept` و `thenCompose` پشتیبانی می‌کند.

37. **تفاوت بین `thenApply` و `thenCompose` چیست؟**
    - `thenApply(Function)`: نتیجه قبلی را می‌گیرد و یک مقدار جدید برمی‌گرداند (تبدیل ساده).
    - `thenCompose(Function)`: نتیجه قبلی را می‌گیرد و یک `CompletionStage` جدید برمی‌گرداند و آن را "تخت" (Flatten) می‌کند (برای جلوگیری از تودرتویی `CompletableFuture<CompletableFuture<T>>`).

---

#### ۱۰. سوالات کدنویسی و سناریومحور

38. **چگونه با استفاده از Stream ها، دومین حقوق (Salary) بالاتر را از یک لیست از کارمندان پیدا می‌کنید؟**
    این یک سوال کلاسیک مصاحبه است. یک راه‌حل رایج به این صورت است:
    ```java
    Optional<Double> secondHighest = employees.stream()
        .map(Employee::getSalary)
        .distinct()
        .sorted(Comparator.reverseOrder())
        .skip(1)
        .findFirst();
    ```
    (با فرض اینکه `employees` لیستی از اشیاء `Employee` با متد `getSalary` باشد).

39. **چگونه یک لیست از رشته‌ها را به یک `Map` تبدیل می‌کنید که کلید آن رشته و مقدار آن طول رشته باشد؟**
    ```java
    Map<String, Integer> map = list.stream()
        .collect(Collectors.toMap(
            s -> s,          // Key mapper
            String::length   // Value mapper
        ));
    ```

40. **چگونه عناصر یک لیست را بر اساس یک ویژگی خاص (مثلاً دپارتمان) گروه‌بندی می‌کنید؟**
    ```java
    Map<String, List<Employee>> byDept = employees.stream()
        .collect(Collectors.groupingBy(Employee::getDept));
    ```

41. **تفاوت `peek` و `forEach` در Stream چیست؟**
    - `peek`: یک عملیات **Intermediate** است که عمدتاً برای **اشکال‌زدایی (Debugging)** استفاده می‌شود تا ببینید عناصر در طول پردازش چه شکلی هستند. Stream را مصرف نمی‌کند.
    - `forEach`: یک عملیات **Terminal** است که Stream را مصرف کرده و برای هر عنصر یک عارضه جانبی (Side Effect) انجام می‌دهد.

42. **چه زمانی باید از Stream و چه زمانی از حلقه `for` استفاده کرد؟**
    - از **Stream** برای خطوط لوله اعلانی (Declarative Pipelines) که شامل تبدیل، فیلتر کردن و جمع‌آوری هستند، استفاده کنید، جایی که **خوانایی** اولویت دارد.
    - از **حلقه `for`** برای عملیات‌های ساده، زمانی که عملکرد (Performance) بسیار حیاتی است (چون Stream سربار دارد)، یا زمانی که نیاز به کنترل دقیق بر روی جریان (مثل `break` یا `continue` در شرایط پیچیده) دارید، استفاده کنید.

---

### 💎 جمع‌بندی و نکات کلیدی مصاحبه

- **تمرکز بر Stream API**: همانطور که از منابع پیداست، بخش بزرگی از سوالات مصاحبه جاوا ۸ حول **Stream API** و توانایی حل مسائل با آن می‌چرخد.
- **درک مفاهیم بنیادی**: فقط حفظ کردن سینتکس کافی نیست. باید بتوانید توضیح دهید **چرا** لامبداها Stateless هستند، **چرا** Stream ها Lazy هستند، و **چه زمانی** استفاده از `Optional` یا `Parallel Stream` مناسب نیست.
- **آمادگی برای سوالات کدنویسی**: انتظار می‌رود که بتوانید در یک ادیتور مشترک، مسائلی مانند "دومین حقوق بالاتر" یا "گروه‌بندی بر اساس یک فیلد" را با Stream ها پیاده‌سازی کنید.
- **دانستن محدودیت‌ها**: مصاحبه‌کننده‌های باتجربه ممکن است بپرسند "چه زمانی از Stream استفاده **نکنید**؟" یا "خطرات استفاده از `parallelStream()` چیست؟". آماده بودن برای این سوالات نشان‌دهنده درک عمیق است.

این مجموعه سوالات، یک نقشه راه کامل برای مرور و تسلط بر مباحث جاوا ۸ قبل از مصاحبه است. اگر روی موضوع خاصی مثل `CompletableFuture` یا `Stream`های موازی نیاز به توضیح بیشتری دارید، می‌توانیم عمیق‌تر بررسی کنیم.
</div>



<!-- SOURCE: 1.md -->
# File: 1.md

# File: /pragraming/javaCore/oop java/1.md

# Learning OOP in Java — Step by Step

Below is a progressive roadmap. Each stage builds on the previous one, with runnable code and a small exercise. Don't skip stages — OOP concepts only click when they stack.

---

## Stage 0 — Prerequisites (quick check)

Before OOP, you should be comfortable with:
- Variables, data types, `if`/`for`/`while`
- Methods (parameters, return values)
- Arrays
- `static` vs instance basics

If any feel shaky, spend a day on them first.

---

## Stage 1 — Classes & Objects (the foundation)

A **class** is a blueprint. An **object** is an instance of that blueprint.

```java
public class Dog {
    // Fields (state)
    String name;
    int age;

    // Method (behavior)
    void bark() {
        System.out.println(name + " says woof!");
    }
}

public class Main {
    public static void main(String[] args) {
        Dog rex = new Dog();   // create object
        rex.name = "Rex";
        rex.age = 3;
        rex.bark();            // Rex says woof!
    }
}
```

**Key ideas:**
- `new` allocates memory and calls a **constructor**
- Each object has its **own copy** of instance fields
- Add an explicit constructor:

```java
public class Dog {
    String name;
    int age;

    public Dog(String name, int age) {   // constructor
        this.name = name;                // 'this' = current object
        this.age = age;
    }
}
// usage: Dog d = new Dog("Rex", 3);
```

**Exercise 1:** Make a `Book` class with `title`, `author`, `pages`. Add a constructor and a `describe()` method.

---

## Stage 2 — Encapsulation (protect your data)

Hide internal state behind `private` fields and expose controlled access via public methods.

```java
public class BankAccount {
    private double balance;              // hidden

    public BankAccount(double initial) {
        if (initial < 0) throw new IllegalArgumentException("Negative balance");
        this.balance = initial;
    }

    public double getBalance() {         // read-only access
        return balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Bad amount");
        balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0 || amount > balance)
            throw new IllegalArgumentException("Invalid withdrawal");
        balance -= amount;
    }
}
```

**Why it matters:** you control the rules. No one can do `account.balance = -999`.

**Access modifiers to know:**

| Modifier    | Visible to                          |
|-------------|-------------------------------------|
| `private`   | Same class only                     |
| *(default)* | Same package                        |
| `protected` | Same package + subclasses           |
| `public`    | Everyone                            |

**Exercise 2:** Build a `Thermostat` class with a private `temperature` field (valid range 10–30). Provide `increase()`/`decrease()` methods that clamp the value.

---

## Stage 3 — Inheritance (reuse & extend)

A subclass **extends** a superclass and inherits its fields/methods.

```java
public class Animal {
    protected String name;

    public Animal(String name) {
        this.name = name;
    }

    public void eat() {
        System.out.println(name + " is eating");
    }
}

public class Cat extends Animal {
    public Cat(String name) {
        super(name);          // call parent constructor — required
    }

    public void purr() {
        System.out.println(name + " purrs");
    }
}
```

Usage:

```java
Cat c = new Cat("Whiskers");
c.eat();     // inherited
c.purr();    // own method
```

**Rules to remember:**
- `super(...)` must be the first statement in the subclass constructor
- Java is **single inheritance** for classes (one parent only)
- `protected` = accessible to subclasses even in other packages
- Use `@Override` on methods you redefine (Stage 4) — compiler checks it

**Exercise 3:** Create `Vehicle` with a `move()` method, then `Car` and `Bike` subclasses. Give each its own extra method.

---

## Stage 4 — Polymorphism (one name, many forms)

Two meanings:

**1. Method overriding (runtime polymorphism):**

```java
public class Animal {
    public void speak() {
        System.out.println("...");
    }
}

public class Dog extends Animal {
    @Override
    public void speak() { System.out.println("Woof"); }
}

public class Cat extends Animal {
    @Override
    public void speak() { System.out.println("Meow"); }
}

public class Main {
    public static void main(String[] args) {
        Animal[] zoo = { new Dog(), new Cat(), new Dog() };
        for (Animal a : zoo) {
            a.speak();       // Woof, Meow, Woof — decided at runtime
        }
    }
}
```

The **declared type** is `Animal`, but the **actual object type** decides which `speak()` runs. That's **dynamic dispatch**.

**2. Method overloading (compile-time):**

```java
public void print(int x)    { ... }
public void print(String s) { ... }
public void print(int x, int y) { ... }
```

Same name, different parameter lists.

**Upcasting vs downcasting:**

```java
Animal a = new Dog();        // upcast — always safe
a.speak();                   // Woof

if (a instanceof Dog) {      // check type
    Dog d = (Dog) a;         // downcast — safe after check
    d.fetch();               // Dog-specific method
}
```

**Exercise 4:** Create `Animal` → `Bird`, `Fish`. Override `move()` in each (`fly` vs `swim`). Loop over an `Animal[]` and call `move()`.

---

## Stage 5 — Abstraction (abstract classes & interfaces)

### Abstract classes

You **can't instantiate** them. They can have abstract methods (no body) that subclasses must implement.

```java
public abstract class Shape {
    public abstract double area();      // subclasses MUST implement

    public void describe() {            // concrete method allowed
        System.out.println("Area = " + area());
    }
}

public class Circle extends Shape {
    private final double r;
    public Circle(double r) { this.r = r; }
    @Override public double area() { return Math.PI * r * r; }
}

public class Rectangle extends Shape {
    private final double w, h;
    public Rectangle(double w, double h) { this.w = w; this.h = h; }
    @Override public double area() { return w * h; }
}
```

### Interfaces

A contract of **what** a class can do (no state, behavior only).

```java
public interface Flyable {
    void fly();                        // implicitly public & abstract
}

public class Bird implements Flyable {
    @Override public void fly() {
        System.out.println("Flapping wings");
    }
}
```

**Power of interfaces:** a class can implement **many** interfaces.

```java
public interface Swimmable { void swim(); }

public class Duck implements Flyable, Swimmable {
    @Override public void fly()  { System.out.println("Duck flies"); }
    @Override public void swim() { System.out.println("Duck swims"); }
}
```

Interfaces can also have `default` methods (with a body) since Java 8:

```java
public interface Greeter {
    void greet();
    default void greetLoudly() { greet(); greet(); }
}
```

**When to use which?**

| Use | Abstract class | Interface |
|-----|---------------|-----------|
| Shared state (fields) | ✅ | ❌ |
| Shared implementation | ✅ | ✅ (default methods) |
| Multiple "is-a" contracts | ❌ | ✅ |
| "Is-a" with common base logic | ✅ | partly |

**Exercise 5:** Define `PaymentMethod` interface with `pay(double amount)`. Implement `CreditCard`, `PayPal`, `Bitcoin`. Write a `checkout(PaymentMethod p, double total)` method.

---

## Stage 6 — Putting it all together

Here's a small program using all four pillars:

```java
abstract class Employee {
    private final String name;          // encapsulation

    Employee(String name) { this.name = name; }

    public String getName() { return name; }
    public abstract double monthlyPay();   // abstraction
}

interface Payable {
    double monthlyPay();
}

class SalariedEmployee extends Employee implements Payable {
    private final double salary;
    SalariedEmployee(String name, double salary) { super(name); this.salary = salary; }
    @Override public double monthlyPay() { return salary; }
}

class HourlyEmployee extends Employee implements Payable {
    private final double rate, hours;
    HourlyEmployee(String name, double rate, double hours) {
        super(name); this.rate = rate; this.hours = hours;
    }
    @Override public double monthlyPay() { return rate * hours; }
}

public class Main {
    public static void main(String[] args) {
        Employee[] staff = {
            new SalariedEmployee("Ann", 5000),
            new HourlyEmployee("Bob", 20, 160)
        };
        for (Employee e : staff) {              // polymorphism
            System.out.println(e.getName() + ": $" + e.monthlyPay());
        }
    }
}
```

**Exercise 6:** Build a small `Library` system: `LibraryItem` (abstract) → `Book`, `DVD`. `User` borrows items. Use encapsulation (private fields), inheritance, an interface like `Borrowable`, and polymorphism to process a `List<LibraryItem>`.

---

## Stage 7 — What to learn next

Once you're comfortable with the above, move on to:

1. **Composition over inheritance** — "has-a" vs "is-a". Prefer fields of other objects.
2. **`equals()`, `hashCode()`, `toString()`** — override correctly.
3. **SOLID principles** (start with Single Responsibility and Open/Closed).
4. **Generics** (`List<T>`, `<T extends Comparable<T>>`).
5. **Interfaces in modern Java** — `Comparable`, `Comparator`, `Runnable`.
6. **Design patterns** — Factory, Strategy, Observer (you'll start seeing them everywhere).
7. **Records** (Java 16+) for immutable data classes.

---

## Suggested daily plan (2 weeks)

| Day | Focus |
|-----|-------|
| 1–2 | Stage 1 (classes, objects, constructors) |
| 3–4 | Stage 2 (encapsulation, access modifiers) |
| 5–6 | Stage 3 (inheritance, `super`) |
| 7–8 | Stage 4 (overriding, up/downcasting) |
| 9–10 | Stage 5 (abstract classes + interfaces) |
| 11–12 | Stage 6 (combined mini-project) |
| 13–14 | Stage 7 start + refactor earlier exercises |

**Golden rule:** after each stage, **write the exercise from scratch** — don't copy the examples. Typing from memory is what makes it stick.

Want me to go deeper on any single stage (e.g., a full walkthrough of interfaces, or a guided mini-project)? Just say which one.



<!-- SOURCE: s1.md -->
# File: s1.md

# File: /pragraming/javaCore/oop java/s1.md

# Stage 1 — Classes & Objects, In Depth

This is the most important stage. Everything else in OOP (inheritance, polymorphism, interfaces) is built on top of the two ideas here: **a class is a blueprint, an object is an instance of it**. If you get this stage right, the rest of the course is smooth.

I'll go from mental model → syntax → memory → common bugs → exercises with solutions.

---

## 1. The mental model

| Concept | Analogy | In Java |
|---------|---------|---------|
| **Class** | The architect's blueprint for a house | Source code: `public class Dog { ... }` |
| **Object** | An actual house built from that blueprint | Runtime value created with `new Dog()` |
| **Field** | A room in the house (state) | `String name;` inside the class |
| **Method** | Something you can do in the house (behavior) | `void bark() { ... }` |

One blueprint → many houses. One `Dog` class → many `Dog` objects, each with its **own** `name` and `age`.

```java
Dog rex  = new Dog("Rex", 3);
Dog luna = new Dog("Luna", 5);
// Two separate objects. Changing rex.name does NOT change luna.name.
```

---

## 2. Anatomy of a class

```java
public class Dog {          // 1. class declaration

    // 2. FIELDS (instance variables) — the object's state
    private String name;
    private int age;

    // 3. CONSTRUCTOR — how to build a new object
    public Dog(String name, int age) {
        this.name = name;
        this.age = age;
    }

    // 4. METHODS — what the object can do
    public void bark() {
        System.out.println(name + " says woof!");
    }

    public int getAge() {
        return age;
    }

    public void haveBirthday() {
        age++;                 // mutates this object's state
    }
}
```

The four building blocks: **class header → fields → constructor(s) → methods**. That's the skeleton of almost every class you'll ever write.

---

## 3. Creating objects — what `new` actually does

```java
Dog rex = new Dog("Rex", 3);
```

This line does **four things** in order:

1. **`new Dog(...)`** → allocate memory on the **heap** for a fresh `Dog` object
2. Run the constructor → set fields to passed values
3. Return a **reference** (a pointer, essentially) to that object
4. Store the reference in the local variable `rex` on the **stack**

### Stack vs Heap (crucial picture)

```
STACK                          HEAP
┌────────────┐                ┌──────────────────────┐
│ rex  ──────┼───────────────▶│ Dog object           │
│            │                │  name = "Rex"        │
│ luna ──────┼───────────────▶│  age  = 3            │
└────────────┘                ├──────────────────────┤
                              │ Dog object           │
                              │  name = "Luna"       │
                              │  age  = 5            │
                              └──────────────────────┘
```

- **Stack:** local variables, short-lived, tiny. Holds **references**, not the objects.
- **Heap:** all objects. Managed by the garbage collector.
- `rex` and `luna` are **not** the dogs — they are **addresses** of the dogs.

### The aliasing trap (very important)

Because variables hold *references*, two variables can point to the **same** object:

```java
Dog a = new Dog("Rex", 3);
Dog b = a;               // NOT a copy — b points to the same object

b.haveBirthday();        // mutates the shared object
System.out.println(a.getAge());   // 4 !  a sees the change too
```

If you want a real copy, you must create a new object (`new Dog(a.getName(), a.getAge())`) — copying references is not copying objects.

### `null`

```java
Dog d = null;      // d points to nothing
d.bark();          // 💥 NullPointerException
```

`null` means "no object". Reading fields or calling methods through `null` crashes. This is one of the most common Java bugs — always check for `null` if a reference might not be set.

---

## 4. Constructors in depth

### Rules

- Name **must** match the class name, no return type
- Called automatically by `new`
- Can be overloaded (multiple constructors, different parameter lists)

```java
public class Dog {
    private String name;
    private int age;

    public Dog(String name, int age) { this.name = name; this.age = age; }

    public Dog(String name) { this(name, 0); }   // delegates to the other constructor

    public Dog() { this("Unnamed", 0); }         // no-arg
}
```

**Two rules that trip everyone up:**

1. **`this(...)` must be the first statement** in the constructor. You cannot put a `System.out.println` before it.
2. **The compiler only gives you a free no-arg constructor if you declared *no* constructors at all.** Once you write `Dog(String, int)`, `new Dog()` will **not compile** unless you add a no-arg constructor yourself.

```java
public class Dog {
    private String name;
    public Dog(String name) { this.name = name; }
}
// new Dog();    ❌ compile error — no no-arg constructor exists
```

### `this` — the current object

`this` refers to the object you're inside of.

```java
public Dog(String name) {
    this.name = name;    // "this.name" = the field; "name" = the parameter
}
```

The two `name`s are different variables — `this.name` is the field on the object; `name` (unqualified) resolves to the parameter, which **shadows** the field. Without `this.`, you'd assign the parameter to itself and the field would stay `null`. This is the #1 rookie bug.

---

## 5. Instance vs static members

```java
public class Counter {
    private int count;                    // instance: each object has its own
    private static int totalCreated = 0;  // static: shared across ALL objects

    public Counter() {
        totalCreated++;
    }

    public void increment() { count++; }   // operates on this object's count
    public int getCount()   { return count; }
    public static int getTotalCreated() { return totalCreated; }
}
```

```java
Counter c1 = new Counter();
Counter c2 = new Counter();
c1.increment();               // only c1.count changes

System.out.println(c1.getCount());        // 1
System.out.println(c2.getCount());        // 0
System.out.println(Counter.getTotalCreated()); // 2 — called on the class, not an object
```

**Rules:**
- Instance fields/methods → belong to each object, accessed via `obj.field`
- Static fields/methods → belong to the class itself, accessed via `ClassName.field`
- A static method **cannot** touch instance fields directly (there's no `this`)
- `main` is `static` — that's why it can run without any object existing

**When to use static:** constants (`Math.PI`), utility methods (`Math.max`), counters of instances. **When NOT to:** almost everything else — default to instance.

---

## 6. Methods on objects

```java
public class Rectangle {
    private double width;
    private double height;

    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    public double area() {                 // returns a value
        return width * height;
    }

    public void grow(double factor) {      // mutates state, returns nothing
        width  *= factor;
        height *= factor;
    }

    public boolean isSquare() {            // returns boolean
        return width == height;
    }
}
```

### Parameters are passed **by value** — always

For primitives, the value is copied:

```java
void tryToChange(int x) { x = 999; }
int n = 5;
tryToChange(n);
System.out.println(n);     // 5 — unchanged
```

For objects, the **reference** is copied — so you can mutate the object, but you can't reseat the caller's variable:

```java
void rename(Dog d) {
    d.name = "Buddy";   // ✅ mutates the caller's object
    d = new Dog("Other");  // ❌ only rebinds the local copy — caller sees nothing
}
```

```java
Dog rex = new Dog("Rex", 3);
rename(rex);
System.out.println(rex.name);   // "Buddy", not "Other"
```

This is **pass-by-value-of-the-reference** (often shortened to "pass-by-value"). Java never passes objects themselves — it copies the arrow.

---

## 7. Field defaults vs local variable rules

| Where | Default value if not initialized |
|-------|----------------------------------|
| Instance fields (`private int age;`) | `0`, `false`, `null`, `0.0` |
| Static fields | Same defaults |
| **Local variables** (inside methods) | **No default — must initialize or compile error** |

```java
public class Example {
    private int field;               // automatically 0

    public void method() {
        int local;
        System.out.println(local);   // ❌ compile error: might not be initialized
    }
}
```

---

## 8. Common beginner mistakes (checklist)

1. **Forgetting `this.`** in the constructor → field stays `null`/`0`.
2. **Thinking `b = a` copies the object** → it just copies the reference (aliasing).
3. **Calling a method on `null`** → `NullPointerException`.
4. **Declaring a constructor and then trying `new Foo()`** → won't compile.
5. **Using `==` to compare objects** → compares references, not contents. (For now, note it; `equals` comes later. For strings you can already use `.equals()`.)
6. **Making everything `static`** to avoid creating objects → you lose the whole point of OOP.
7. **Putting `System.out.println` before `this(...)`** in a chained constructor → compile error.
8. **Assuming objects are copied when passed to a method** → the reference is copied, the object is shared.

---

## 9. Exercises (do these by hand, no copy-paste)

### Exercise A — Rectangle
Create a `Rectangle` class with private `width` and `height` fields and a constructor. Add `area()`, `perimeter()`, `isSquare()`, and a `scale(double factor)` method that multiplies both sides.

<details><summary>Solution</summary>

```java
public class Rectangle {
    private double width;
    private double height;

    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    public double area()      { return width * height; }
    public double perimeter() { return 2 * (width + height); }
    public boolean isSquare() { return width == height; }

    public void scale(double factor) {
        width  *= factor;
        height *= factor;
    }

    public double getWidth()  { return width; }
    public double getHeight() { return height; }
}
```
</details>

---

### Exercise B — Counter
Create a `Counter` class with a private `value` field (starts at 0). Add `increment()`, `decrement()` (never below 0), `reset()`, and `getValue()`. Then create **two** counters in `main` and verify they're independent.

<details><summary>Solution</summary>

```java
public class Counter {
    private int value;   // defaults to 0

    public void increment()      { value++; }
    public void decrement()      { if (value > 0) value--; }
    public void reset()          { value = 0; }
    public int  getValue()       { return value; }
}

// in main:
Counter a = new Counter();
Counter b = new Counter();
a.increment(); a.increment();
b.increment();
System.out.println(a.getValue());  // 2
System.out.println(b.getValue());  // 1 — independent
```
</details>

---

### Exercise C — BankAccount (pre-encapsulation)
Create a `BankAccount` with a private `owner` and `balance`. Constructor takes the owner name and an initial balance. Add `deposit(double)` and `withdraw(double)` (no validation yet — that's Stage 2) and a `getBalance()`.

Then write `main` that creates **two** accounts and shows their balances are independent.

<details><summary>Solution</summary>

```java
public class BankAccount {
    private String owner;
    private double balance;

    public BankAccount(String owner, double initialBalance) {
        this.owner = owner;
        this.balance = initialBalance;
    }

    public void deposit(double amount)  { balance += amount; }
    public void withdraw(double amount) { balance -= amount; }
    public double getBalance()          { return balance; }
    public String getOwner()            { return owner; }
}

// main:
BankAccount alice = new BankAccount("Alice", 100);
BankAccount bob   = new BankAccount("Bob", 50);
alice.deposit(25);
System.out.println(alice.getBalance());  // 125.0
System.out.println(bob.getBalance());    // 50.0
```
</details>

---

### Exercise D — Find the bugs (three separate snippets)

**D1:**
```java
public class Point {
    private int x, y;
    public Point(int x, int y) {
        x = x;
        y = y;
    }
    public int getX() { return x; }
}
Point p = new Point(3, 4);
System.out.println(p.getX());
```
**D2:**
```java
public class Person {
    private String name;
    public Person(String name) { this.name = name; }
}
Person p = new Person();    // what's wrong?
```
**D3:**
```java
Person a = new Person("Ann");
Person b = a;
b.name = "Bob";             // (assume name is public for this snippet)
System.out.println(a.name); // what prints, and why?
```

<details><summary>Answers</summary>

**D1:** `x = x` assigns the parameter to itself. The field stays `0`. Fix: `this.x = x;` (same for `y`). Prints `0` instead of `3`.

**D2:** `Person` declares a constructor, so the compiler does **not** provide a no-arg one. `new Person()` → compile error. Fix: add `public Person() { this("Unknown"); }` or call `new Person("X")`.

**D3:** Prints `Bob`. `b = a` copies the **reference**, not the object, so `a` and `b` point to the same `Person`. Mutating through `b` is visible through `a`.
</details>

---

## 10. Quick self-check

Before moving to Stage 2, you should be able to answer these without looking:

1. What is the difference between a class and an object?
2. What does `new` return, and where does the object live (stack or heap)?
3. Why does `Dog a = b` not copy the dog?
4. When does the compiler give you a free no-arg constructor?
5. Why is `this.` needed inside a constructor?
6. Difference between a static field and an instance field?
7. Can a `static` method read an instance field? Why / why not?
8. What happens if you call a method on a `null` reference?
9. Are objects passed by reference in Java? (Trick question — answer carefully.)
10. Give one reason to prefer `private` fields over `public` ones. (Hint: you'll formalize this in Stage 2 as *encapsulation*.)

---

## What's next

You now have the skeleton: **class → fields → constructor → methods → object → reference**. Stage 2 takes those `private` fields you've been writing and turns the idea into a discipline: **encapsulation** — *why* you hide state, how to expose it safely, and how to enforce invariants inside the class (like "balance can never go negative").

When you're ready, say **"Stage 2"** and I'll go just as deep — including the access-modifier decision table, getters vs setters vs behavior methods, the "tell, don't ask" principle, and exercises where you'll catch a class being mutated through a leaky reference.



<!-- SOURCE: s2.md -->
# File: s2.md

# File: /pragraming/javaCore/oop java/s2.md

# Stage 2 — Encapsulation, In Depth

Stage 1 gave you the skeleton: **fields, constructor, methods, objects**. Stage 2 answers the question *"why does every field I write say `private`?"* — and more importantly, teaches you that a **setter is not the point of encapsulation**. Encapsulation is about **protecting invariants**: rules about the object's state that must always be true.

If you get this stage right, your Stage 3+ code (inheritance, polymorphism) will have a solid base. If you skip it, you'll write classes that can be put into impossible states and spend hours debugging.

---

## 1. The problem: public fields let anyone break the rules

Start with a class that has a `public` field and a rule: *balance can never go negative*.

```java
public class BankAccount {
    public String owner;
    public double balance;          // anyone can touch this

    public BankAccount(String owner, double balance) {
        this.owner = owner;
        this.balance = balance;
    }
}
```

Now look at what callers can do:

```java
BankAccount acct = new BankAccount("Alice", 100);

acct.balance = -5000;                 // "balance can never be negative" — broken
acct.balance = Double.NaN;            // broken
acct.balance = acct.balance * 1.07;   // every caller reimplements the rule
acct.owner  = "";                     // invariants on owner ignored
```

Three separate problems:

1. **No rule enforcement** — the class has a stated invariant but cannot defend it.
2. **Every caller duplicates logic** — the "how do I change balance" rule is now in 12 places.
3. **No future flexibility** — say you want to log every deposit. You have to touch every call site.

**Encapsulation fixes this by making the state `private` and exposing only meaningful operations:**

```java
public class BankAccount {
    private String owner;
    private double balance;

    public BankAccount(String owner, double initialBalance) {
        if (owner == null || owner.isBlank())
            throw new IllegalArgumentException("Owner is required");
        if (initialBalance < 0)
            throw new IllegalArgumentException("Balance can't be negative");
        this.owner = owner;
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Deposit must be positive");
        balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0 || amount > balance)
            throw new IllegalArgumentException("Invalid withdrawal");
        balance -= amount;
    }

    public double getBalance() { return balance; }
    public String getOwner()   { return owner; }
}
```

Callers now go through `deposit`/`withdraw`, which **enforce the rule** at the boundary. Nobody can write `balance = -5000` because `balance` is invisible outside the class.

**Key idea:** encapsulate state → expose *behavior*. The class is now the single authority for how its state can change.

---

## 2. Access modifiers in full

Java has four levels. You already saw the table in Stage 1; now let's understand when each is right.

| Modifier | Visible to | Use when |
|----------|-----------|----------|
| `private` | The same class only | **Default.** Every field, and any helper method that's not part of the API. |
| *(package-private — no keyword)* | Same class **and** any class in the same package | Classes that collaborate closely within a package (e.g. `Engine` and `Car` in `com.myapp.car`) but shouldn't be public. |
| `protected` | Same package **+ subclasses in other packages** | Only when designing for inheritance. You'll meet it properly in Stage 3; for now, treat it as "package-private plus subclasses." |
| `public` | Everyone | Only the methods you want other code to call. |

**Rule of thumb:**

- **Fields → `private`, always.** (A `public static final` constant is the only exception — see §7.)
- **Methods → start `private`, widen to `public` only if a caller needs it.** Begin strict and relax; not the other way around.
- **Classes → `public` for API classes; package-private for internal helpers.**

### `package-private` — the option people forget

```java
package com.shop;

public class Order {
    private final OrderLine[] lines;
    // ...
}

// same package, NOT public:
class OrderLine {        // helper class, only the shop package knows about it
    String product;
    int quantity;
}
```

`OrderLine` has no `public` keyword — it's package-private. Only classes in `com.shop` can see it. If a class is genuinely an implementation detail, keep it package-private so the rest of the world can't depend on it.

### `protected` — a warning

`protected` is **not** "a bit more private than public". It leaks fields to every subclass, including subclasses in other packages, and subclasses can break invariants. Until Stage 3 says otherwise, **do not use `protected` on fields.** Use it on methods only when you deliberately want a hook for subclasses.

---

## 3. Getters and setters — the truth

You've been taught "fields are private, so add getters and setters." That's **half right**. Here's the nuanced version.

### A getter is usually fine

Reading state is usually safe. `getBalance()` doesn't let a caller corrupt anything **as long as the returned value isn't a mutable object owned by the class** (big caveat — §6).

### A setter is often a design smell

```java
// Bad — this is a public field with extra steps
public void setBalance(double balance) { this.balance = balance; }
```

This is no better than `public double balance;` for rule enforcement. Callers can still push `balance` to any value. Worse, it *looks* encapsulated, so reviewers won't notice.

**Instead of a setter, expose a *behavior*:**

```java
// Good — the class decides what "change balance" means
public void deposit(double amount)  { /* validate, then add */ }
public void withdraw(double amount) { /* validate, then subtract */ }
```

The caller says *what* they want ("I want to deposit 50"), not *how* to change the internal number. The class controls the how.

### When is a setter acceptable?

Only when all three are true:

1. The field has **no cross-field invariant** (e.g. `name` on a user profile).
2. The field can take **any** value of its type (or validation is self-contained).
3. The change is a legitimate **operation**, not a hack.

```java
public class UserProfile {
    private String displayName;

    public void setDisplayName(String name) {     // OK — this IS the operation
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name required");
        this.displayName = name;
    }
}
```

Contrast with `BankAccount`: `setBalance` would be wrong because balance is governed by *deposit* and *withdraw*, not arbitrary assignment.

### The "tell, don't ask" principle

> **Don't ask an object for its data and do the work yourself. Tell the object what to do.**

```java
// ASK (bad) — caller pulls out data, mutates it, puts it back
if (account.getBalance() >= amount) {
    account.setBalance(account.getBalance() - amount);
}

// TELL (good) — the account enforces the rule
account.withdraw(amount);
```

The **ask** version has the rule `balance >= amount` in the caller. If the account later has an overdraft fee, or a minimum balance, or a daily limit, you must fix every caller. The **tell** version has one place to change.

Signs you're violating "tell, don't ask":
- You write `x.getA()` then `x.setA(...)` in the same block.
- A caller checks a condition on the object *before* calling a method that could have checked it.
- A method is a thin wrapper around a setter.

If you see this pattern, push the logic **into the object**.

---

## 4. Invariants — the real point of encapsulation

An **invariant** is a statement about an object that must be true for the object to be valid. Examples:

| Class | Invariant |
|-------|-----------|
| `BankAccount` | `balance >= 0` |
| `Rectangle` | `width > 0 && height > 0` |
| `Date` | `month ∈ [1,12]`, `day ∈ [1, daysInMonth]` |
| `Temperature` | `celsius >= -273.15` (absolute zero) |
| `Stack` | `size >= 0` |

**Encapsulation is the discipline of enforcing invariants at every entry point.** Concretely:

### Enforce in the constructor

If you can't create a valid object, don't create it:

```java
public Rectangle(double width, double height) {
    if (width <= 0 || height <= 0)
        throw new IllegalArgumentException("Sides must be positive");
    this.width = width;
    this.height = height;
}
```

Otherwise you can build an "impossible" rectangle of width `-3`, and every method on it will behave strangely.

### Enforce in every mutator

```java
public void setWidth(double width) {
    if (width <= 0)
        throw new IllegalArgumentException("Width must be positive");
    this.width = width;
}
```

### Fail fast, fail loudly

```java
throw new IllegalArgumentException("Width must be positive, got " + width);
```

Do **not** silently clamp ("if width < 0, set width = 1") unless that's the documented behavior. Silent corrections hide bugs; loud exceptions find them.

### Every field should be covered

Ask yourself: *"Can this field be set to a value that breaks a rule, from outside?"* If yes, you have a leak.

```java
public class Timer {
    private int seconds;
    public Timer() { this.seconds = 0; }

    public void tick()      { seconds++; }              // ✅ invariant: seconds >= 0 holds
    // no setter — no way to break it
}
```

---

## 5. Immutability — the strongest form of encapsulation

An **immutable** object cannot change after construction. Immutable objects:

- Can't be broken by callers — **any state you pass out is safe forever**
- Can be **shared freely** across threads (no race conditions)
- Are simpler to reason about

### How to write one

```java
public final class Money {
    private final long cents;
    private final String currency;

    public Money(long cents, String currency) {
        if (currency == null || currency.isBlank())
            throw new IllegalArgumentException("Currency required");
        this.cents = cents;
        this.currency = currency;
    }

    public long getCents()      { return cents; }
    public String getCurrency() { return currency; }

    // "change" is done by returning a NEW object
    public Money plus(Money other) {
        if (!this.currency.equals(other.currency))
            throw new IllegalArgumentException("Currency mismatch");
        return new Money(this.cents + other.cents, this.currency);
    }
}
```

```java
Money a = new Money(100, "USD");
Money b = a.plus(new Money(50, "USD"));   // a is unchanged; b is $1.50
```

**Four rules for immutability:**

1. `private` fields
2. `final` fields (set once, in the constructor)
3. **No setters** — mutate by returning new objects
4. **No reference leaks** — constructors and getters must copy mutable inputs/outputs (see §6)

### `final` is not the same as immutable

This trips people up constantly:

```java
public class Basket {
    private final List<String> items = new ArrayList<>();  // reference is final…
    public List<String> getItems() { return items; }       // …but the list itself is mutable
}

Basket b = new Basket();
b.getItems().add("shoes");    // ✅ compiles — the reference didn't change, contents did
```

`final` freezes the **arrow**, not the **object at the end of the arrow**. For true immutability, the object must be immutable too (see §6 for how to return the list safely).

### `final` fields are the default

Make **every field `final` unless you have a concrete reason it must change.** Constructors plus final fields are how most well-designed classes look. If a field needs to change, that change should be through a **named behavior method** (`deposit`, `tick`), not a setter.

---

## 6. Leaky references — the encapsulation bug that hides

You made the field `private`. You added getters and setters. **You are still leaking state**, if any field holds a **mutable object** (arrays, `List`, `Date`, `StringBuilder`, or your own mutable classes). This is a Stage 1 aliasing problem in encapsulation clothing.

### The leak in the getter

```java
public class Basket {
    private final List<String> items = new ArrayList<>();

    public Basket() { items.add("apple"); }

    public List<String> getItems() { return items; }    // ⚠️ LEAK
}
```

```java
Basket b = new Basket();
b.getItems().clear();               // 💥 wiped the internals of the basket
b.getItems().add("bomb");           // 💥 anyone can now mutate the basket
```

The caller got the **same list object** the basket is using. This is exactly the Stage 1 aliasing trap — a copied reference, not a copied object.

**Fix — return a copy (defensive copy):**

```java
public List<String> getItems() {
    return new ArrayList<>(items);   // caller gets their own copy
}
```

Or for arrays:

```java
public int[] getScores() {
    return scores.clone();
}
```

Or return an **unmodifiable view** (Java 9+):

```java
public List<String> getItems() {
    return List.copyOf(items);       // immutable copy
}
// or: return Collections.unmodifiableList(items);   // live but throws on mutation
```

### The leak in the constructor (the one everyone forgets)

```java
public class Basket {
    private final List<String> items;

    public Basket(List<String> items) {
        this.items = items;          // ⚠️ LEAK — the caller still has a handle
    }
}
```

```java
List<String> mine = new ArrayList<>(List.of("apple"));
Basket b = new Basket(mine);
mine.add("bomb");                    // 💥 basket now "contains" a bomb
System.out.println(b.getItems());    // [apple, bomb]
```

**Fix — copy on the way in:**

```java
public Basket(List<String> items) {
    this.items = new ArrayList<>(items);   // own copy — callers can't mutate it
}
```

### The two-way rule (memorize this)

> **Copy on the way in. Copy on the way out.**
>
> - Constructor: copy any mutable parameter before storing it.
> - Getter: copy any mutable field before returning it.
>
> If the field is immutable (String, Integer, your own `Money`), no copy is needed — that's exactly why immutability is worth the effort.

### The same bug with arrays

```java
public class GradeBook {
    private final int[] scores;

    public GradeBook(int[] scores) {
        this.scores = scores.clone();              // copy IN
    }

    public int[] getScores() {
        return scores.clone();                     // copy OUT
    }
}
```

Forget either clone and a caller can rewrite every grade behind the class's back.

### `Date` — the classic trap

`java.util.Date` is mutable — `date.setTime(...)` changes it. If you store a `Date` and return it, callers can rewrite it. Solutions: copy with `new Date(date.getTime())`, or use `java.time.LocalDate`/`Instant` (immutable by design — prefer them).

---

## 7. Exceptions to "private fields" — constants

One legitimate reason for a `public` field: a **constant**. Use `public static final` (all three modifiers):

```java
public class Physics {
    public static final double GRAVITY = 9.81;       // fine — a well-known constant
    public static final String APP_NAME = "MyApp";
}
```

Rules for constants:

- `public static final` on a field of **primitive or immutable type**
- Naming: `UPPER_SNAKE_CASE` (Java convention)
- They cannot change — so exposing them is safe

**But not for `public static final List`:**

```java
public static final List<String> CODES = new ArrayList<>();   // ⚠️ mutable contents
// CODES.add("x");   // still possible — final only froze the arrow
```

Use `List.of(...)` (immutable) if you need a public constant collection.

---

## 8. Common mistakes (encapsulation edition)

1. **Public fields** — nobody can enforce invariants. Make them `private`.
2. **Getters that return the internal list/array/`Date`** — leak. Copy on the way out.
3. **Constructors that store caller-provided mutable objects** — leak. Copy on the way in.
4. **Setters that just assign** (`setX(x) { this.x = x; }`) — a public field in disguise. Use behavior methods instead.
5. **Getters + setters + logic in the caller** — "ask, don't tell". Move the logic into the class.
6. **Believing `final` makes it immutable** — `final` freezes the reference, not the contents.
7. **Silent clamping** (`if (x < 0) x = 0;`) — hides caller bugs. Throw instead.
8. **Making everything `public` "for flexibility"** — flexibility comes from *changing internals without touching callers*, which requires encapsulation, not the opposite.
9. **Forgetting to validate in every constructor and mutator** — one unguarded path breaks the invariant.
10. **Making classes `final` without thought** — `final` on a class is fine for immutable value types (`Money`), but blocks inheritance. Choose deliberately (Stage 3).

---

## 9. Exercises (do these without looking at the solutions)

### Exercise A — Temperature with a hard limit

Create a `Temperature` class with a private `celsius` field. Enforce `celsius >= -273.15` (absolute zero) in the constructor and in any mutator. Add `getCelsius()`, `getFahrenheit()` (formula: `C * 9/5 + 32`), and `increase(double)`/`decrease(double)` methods that respect the limit. Decide what should happen when someone tries to go below absolute zero — and document your choice in a comment.

<details><summary>Solution</summary>

```java
public class Temperature {
    public static final double ABSOLUTE_ZERO = -273.15;
    private double celsius;

    public Temperature(double celsius) {
        if (celsius < ABSOLUTE_ZERO)
            throw new IllegalArgumentException("Below absolute zero");
        this.celsius = celsius;
    }

    public double getCelsius()    { return celsius; }
    public double getFahrenheit() { return celsius * 9 / 5 + 32; }

    public void increase(double amount) {
        if (amount < 0) throw new IllegalArgumentException("Negative increase");
        if (celsius + amount < ABSOLUTE_ZERO) {
            throw new IllegalArgumentException("Below absolute zero");
        }
        celsius += amount;
    }

    public void decrease(double amount) {
        if (amount < 0) throw new IllegalArgumentException("Negative decrease");
        if (celsius - amount < ABSOLUTE_ZERO) {
            throw new IllegalArgumentException("Below absolute zero");
        }
        celsius -= amount;
    }
}
```
</details>

---

### Exercise B — BankAccount, hardened

Take the `BankAccount` from Stage 1 (Exercise C) and add:

- Constructor rejects null/blank owner and negative initial balance
- `deposit` rejects non-positive amounts
- `withdraw` rejects non-positive amounts and amounts over the balance
- No `setBalance` at all — **deliberately remove it**
- Add `transferTo(BankAccount other, double amount)` that withdraws from `this` and deposits to `other`. **Do it safely: attempt the withdrawal first, and only deposit if it succeeds.** (What happens if the other account rejects the deposit? Reason about it.)

<details><summary>Solution</summary>

```java
public class BankAccount {
    private String owner;
    private double balance;

    public BankAccount(String owner, double initialBalance) {
        if (owner == null || owner.isBlank())
            throw new IllegalArgumentException("Owner is required");
        if (initialBalance < 0)
            throw new IllegalArgumentException("Initial balance can't be negative");
        this.owner = owner;
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
        balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0 || amount > balance)
            throw new IllegalArgumentException("Invalid withdrawal");
        balance -= amount;
    }

    public void transferTo(BankAccount other, double amount) {
        if (other == null) throw new IllegalArgumentException("Destination required");
        withdraw(amount);                 // may throw — nothing deposited yet
        try {
            other.deposit(amount);
        } catch (RuntimeException e) {
            deposit(amount);              // roll back — same account, never fails
            throw e;
        }
    }

    public double getBalance() { return balance; }
    public String getOwner()   { return owner; }
}
```

**Note on transfer:** withdraw first, then deposit, rolling back on failure. This is a preview of "atomic operations" — the operation either fully happens or doesn't. (In real banking you'd use transactions; for now, the rollback pattern is enough.)
</details>

---

### Exercise C — Close the leak

The class below is **broken**: encapsulation is claimed but defeated. Rewrite it so callers cannot mutate the internal state. Write a `main` that *proves* the fix (attempts to mutate from outside and shows the internal state is unchanged).

```java
import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private List<String> songs;

    public Playlist(List<String> songs) {
        this.songs = songs;
    }

    public List<String> getSongs() {
        return songs;
    }

    public void addSong(String song) {
        if (song == null || song.isBlank())
            throw new IllegalArgumentException("Song required");
        songs.add(song);
    }
}
```

<details><summary>Solution</summary>

```java
import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private final List<String> songs;

    public Playlist(List<String> songs) {
        if (songs == null) throw new IllegalArgumentException("List required");
        this.songs = new ArrayList<>(songs);     // copy IN
    }

    public List<String> getSongs() {
        return new ArrayList<>(songs);           // copy OUT
    }

    public void addSong(String song) {
        if (song == null || song.isBlank())
            throw new IllegalArgumentException("Song required");
        songs.add(song);
    }
}
```

```java
List<String> mine = new ArrayList<>(List.of("A"));
Playlist p = new Playlist(mine);

mine.add("B");                       // ignored — playlist copied at construction
System.out.println(p.getSongs());    // [A]

p.getSongs().add("C");               // ignored — we got a copy
System.out.println(p.getSongs());    // [A]
```
</details>

---

### Exercise D — Immutable `Money`

Create an **immutable** `Money` class with `long cents` and `String currency`:

- Constructor validates non-blank currency
- `getCents()`, `getCurrency()`
- `plus(Money)`, `minus(Money)` — each returns a **new** `Money`
- `isZero()`, `isNegative()`
- Operations with a different currency must throw

Prove immutability with `main`: perform several operations and print the original object's value — it must never change.

<details><summary>Solution</summary>

```java
public final class Money {
    private final long cents;
    private final String currency;

    public Money(long cents, String currency) {
        if (currency == null || currency.isBlank())
            throw new IllegalArgumentException("Currency required");
        this.cents = cents;
        this.currency = currency;
    }

    public long getCents()      { return cents; }
    public String getCurrency() { return currency; }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(this.cents + other.cents, currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(this.cents - other.cents, currency);
    }

    public boolean isZero()     { return cents == 0; }
    public boolean isNegative() { return cents < 0; }

    private void requireSameCurrency(Money other) {
        if (other == null || !currency.equals(other.currency))
            throw new IllegalArgumentException("Currency mismatch");
    }

    @Override public String toString() {
        return String.format("%s %.2f", currency, cents / 100.0);
    }
}

// main:
Money a = new Money(100, "USD");
Money b = new Money(50,  "USD");
Money c = a.plus(b);                    // a unchanged
System.out.println(a);                  // USD 1.00
System.out.println(c);                  // USD 1.50
System.out.println(c.minus(b));         // USD 1.00
```
</details>

---

### Exercise E — Find the bugs (encapsulation edition)

For each snippet, state the bug, the consequence, and the fix.

**E1:**
```java
public class Person {
    public String name;
    public int age;
}
```

**E2:**
```java
public class Account {
    private double balance;

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
```

**E3:**
```java
public class Deck {
    private final List<Card> cards = new ArrayList<>();
    public List<Card> getCards() { return cards; }
}
```

**E4:**
```java
public class GradeBook {
    private final int[] scores;
    public GradeBook(int[] scores) { this.scores = scores; }
}
```

**E5:**
```java
public class User {
    private final List<String> roles = new ArrayList<>();
    public User() { roles.add("GUEST"); }
    public List<String> getRoles() { return roles; }
}
// (Hint: it says "final". Is it immutable?)
```

<details><summary>Answers</summary>

**E1:** Public fields — no invariants enforceable. `person.age = -5` compiles. Fix: make fields `private`, add a constructor with validation, add behavior methods.

**E2:** A setter that just assigns — a public field in disguise. `setBalance(-9999)` puts the account in an impossible state. Fix: remove `setBalance`; expose `deposit`/`withdraw` that validate.

**E3:** Getter leaks the internal list. `deck.getCards().clear()` empties the deck. Fix: `return new ArrayList<>(cards);` or `List.copyOf(cards)`.

**E4:** Constructor stores the caller's array. `scores[0] = 999` from outside rewrites the grade book. Fix: `this.scores = scores.clone();`. Also copy on the way out: `getScores()` must return `scores.clone()`.

**E5:** `final` only froze the reference. `user.getRoles().add("ADMIN")` grants admin. Fix: `return List.copyOf(roles);` — and if you want the class to be genuinely immutable, return an unmodifiable copy and never mutate the internal list after construction.
</details>

---

## 10. Self-check

Before moving on, answer these without looking:

1. Why are fields `private`? What problem does it solve?
2. What is an **invariant**? Give three examples of invariants a class might have.
3. Why is a plain setter usually worse than a behavior method? Give one concrete example.
4. What does **"tell, don't ask"** mean in code terms?
5. What's the difference between `private`, package-private, `protected`, and `public`?
6. Give an example where a `public final` field is fine, and one where it's dangerous.
7. What does **"copy on the way in, copy on the way out"** mean, and why do you need *both*?
8. Why doesn't `final` alone make a field immutable? Give an example.
9. If an object is immutable, why don't you need to copy its fields in getters?
10. When you receive a `List` parameter in a constructor, why must you copy it before storing?

---

## What's next

You now have:

- **Stage 1:** classes, objects, fields, constructors, methods, references
- **Stage 2:** private state, controlled access, invariants, immutability, defensive copying

That's a working, well-designed *single* class. Stage 3 introduces the question encapsulation can't answer: **"what do I do when two classes are similar — one is almost the same as the other, but not quite?"** That's **inheritance** — and you'll immediately notice that the `private` / `protected` / `final` decisions you made in Stage 2 determine whether inheritance works well or turns into a mess.

When you're ready, say **"Stage 3"** — I'll go equally deep on: `extends` mechanics, `super(...)`, `@Override`, the constructor chain, when inheritance is the *wrong* tool (composition), the `protected` / `final` decision, and exercises where you refactor a copy-pasted pair of classes into a proper hierarchy.



<!-- SOURCE: s3.md -->
# File: s3.md

# File: /pragraming/javaCore/oop java/s3.md

# Stage 3 — Inheritance, In Depth

Stage 2 ended with a well-designed **single** class: private fields, enforced invariants, defensive copies. Stage 3 attacks a different problem — what to do when **two classes share most of their structure**. Inheritance is the most-requested OOP feature and the **most-abused** one. I'll teach you the mechanics thoroughly and, just as importantly, when **not** to reach for it.

The two ideas that dominate this stage:

1. **`extends`** — a child class inherits the non-private members of a parent, and may add or override.
2. **"Is-a" vs "has-a"** — the design check that separates good inheritance from disaster.

---

## 1. The problem: copy-paste between similar classes

You have a `Car` and a `Bike`. Both move, both have a speed, both have a color. You write:

```java
public class Car {
    private double speed;
    private String color;

    public Car(double speed, String color) {
        if (speed < 0) throw new IllegalArgumentException("Speed");
        this.speed = speed; this.color = color;
    }

    public void move()   { speed += 1; }
    public double getSpeed() { return speed; }
    public String getColor() { return color; }
}

public class Bike {
    private double speed;
    private String color;

    public Bike(double speed, String color) {
        if (speed < 0) throw new IllegalArgumentException("Speed");
        this.speed = speed; this.color = color;
    }

    public void move()   { speed += 1; }
    public double getSpeed() { return speed; }
    public String getColor() { return color; }
}
```

Every rule ("speed can't be negative") is written twice. Fix a bug in one, forget the other. Add a `maxSpeed`, touch both files. This is the problem inheritance is meant to solve: **hoist the shared part into a base class, let the subclasses add what's unique**.

---

## 2. Mechanics: `extends`

```java
public class Vehicle {                   // parent / superclass / base class
    private double speed;
    private String color;

    public Vehicle(double speed, String color) {
        if (speed < 0) throw new IllegalArgumentException("Speed");
        this.speed = speed; this.color = color;
    }

    public void move()         { speed += 1; }
    public double getSpeed()   { return speed; }
    public String getColor()   { return color; }
}

public class Car extends Vehicle {       // child / subclass / derived class
    private int doors;

    public Car(double speed, String color, int doors) {
        super(speed, color);             // call parent constructor
        this.doors = doors;
    }

    public int getDoors() { return doors; }

    @Override
    public void move() {                 // extend behavior
        super.move();                    // call parent version
        System.out.println("Car vrooms");
    }
}
```

```java
Car c = new Car(0, "red", 4);
c.move();               // parent's move() + Car's extra line
System.out.println(c.getSpeed());     // 1  — inherited
System.out.println(c.getColor());     // red — inherited
System.out.println(c.getDoors());     // 4   — own
```

**What is inherited:**

| Member of parent | Inherited by `Car`? | Accessible in `Car`? |
|------------------|:-------------------:|:--------------------:|
| `public` field/method | ✅ | ✅ |
| `protected` field/method | ✅ | ✅ |
| package-private (same package) | ✅ | ✅ |
| package-private (different package) | ✅ *(exists)* | ❌ *(not visible)* |
| `private` field/method | ✅ *(exists in memory)* | ❌ *(not accessible)* |
| **constructor** | ❌ **Never inherited** | — |

**The `private` trap:** the `speed` field of `Vehicle` is *still in every `Car` object* — it occupies memory and holds a value — but `Car`'s methods cannot name it. Only `Vehicle`'s own methods (like `getSpeed()`, `move()`) can touch it. That's a good thing: `Vehicle` keeps control of its invariants even when extended. You'll see in §5 how to *deliberately* expose some state to subclasses with `protected`.

**Constructor is never inherited.** `Vehicle` has a `(double, String)` constructor; `Car` does **not** automatically get a `Car(double, String)`. It must define its own constructor and call `super(...)`.

---

## 3. The constructor chain

Every constructor in Java implicitly calls **one of**:

- `this(...)` — another constructor in the same class, or
- `super(...)` — a parent constructor.

If neither is written explicitly, the compiler inserts `super()` — a **no-arg** call to the parent. This is why inheritance breaks when the parent doesn't have a no-arg constructor:

```java
class Vehicle {
    public Vehicle(double speed) { ... }         // only ctor — no no-arg
}
class Car extends Vehicle {
    public Car() { ... }                         // ❌ compile error
    // compiler inserts super() → Vehicle() → doesn't exist
}
```

Fix: explicitly call `super(...)`:

```java
class Car extends Vehicle {
    public Car(double speed) {
        super(speed);                            // ✅ explicit parent call
    }
}
```

**`super(...)` must be the first statement** in the constructor. Same rule as `this(...)` — and you cannot use both in the same constructor (one or the other).

### Execution order — memorize this

For `new Child(...)`:

```
1. Allocate memory for the Child object (parent fields + child fields, all set to defaults)
2. Child constructor begins → super(...) called
3. Parent constructor begins → super(...) called
4. Object's constructor runs  (Object is the ultimate root — see §7)
5. Parent field initializers run  (e.g. private int x = 5;)
6. Parent constructor body runs
7. Child field initializers run
8. Child constructor body runs
```

Concrete example:

```java
class A {
    int a = 10;
    A() { System.out.println("A ctor, a = " + a); }
}
class B extends A {
    int b = 20;
    B() { System.out.println("B ctor, b = " + b); }
}
class C extends B {
    int c = 30;
    C() { System.out.println("C ctor, c = " + c); }
}

new C();
```

```
A ctor, a = 10
B ctor, b = 20
C ctor, c = 30
```

Fields are initialized **top-down**, constructor bodies run **top-down**. Every object starts from `Object`, then walks down the chain.

**Common bug this exposes:** if a parent constructor calls an **overridden method**, and that method reads a child field, the child field is still at its **default** (0 / null / false) because the child's field initializers haven't run yet. This is the "virtual method in constructor" trap — avoid calling overridable methods from constructors.

```java
class Parent {
    Parent() { print(); }                 // ⚠️ calls overridable method
    void print() { System.out.println("Parent"); }
}
class Child extends Parent {
    String msg = "Child";                 // not initialized yet when print() runs
    @Override void print() { System.out.println(msg); }  // prints null
}
new Child();     // prints "null", not "Child"
```

Rule: **constructors should do only setup, never dispatch to overridable methods.**

---

## 4. `@Override` and the overriding rules

`@Override` is an annotation, not a keyword. Its only job is to let the **compiler check** that you're actually overriding something. If you typo the name (`mov()` instead of `move()`), `@Override` produces a compile error instead of silently creating a *new* method that never gets called.

**Always** put `@Override` on overriding methods. There is no good reason not to.

### The rules

An override must satisfy **all** of these:

| Rule | Example (violation) |
|------|---------------------|
| Same method name | `mvoe()` instead of `move()` |
| Same parameter list (types & order) | `move(int x)` is **overloading**, not overriding |
| Return type is same or a **subtype** (covariant) | `Object move()` when parent returns `String` — invalid |
| **Cannot reduce visibility** | parent `public move()` → child `protected move()` — invalid |
| **Cannot throw broader checked exceptions** | parent `throws IOException` → child `throws Exception` — invalid |
| Method is not `final` | `final void move()` in parent — cannot be overridden |
| Method is not `static` | `static` methods are **hidden**, not overridden (§4.1) |
| Method is not `private` | `private` methods are invisible outside the class — you can "override" them accidentally, but it's not polymorphism |

**Covariant returns** — the override may return a **subtype** of the parent's return type:

```java
class Animal {
    Animal self() { return this; }
}
class Dog extends Animal {
    @Override
    Dog self() { return this; }        // ✅ Dog is a subtype of Animal
}
```

**Visibility narrowing is the most common violation:**

```java
class Parent { public void greet() {} }
class Child extends Parent {
    @Override
    protected void greet() {}          // ❌ cannot reduce from public to protected
}
```

The rule exists because a caller holding a `Parent` reference must be able to call any `public` method — narrowing would break that contract.

### 4.1 Static methods are **hidden**, not overridden

```java
class Parent { static void hello() { System.out.println("Parent"); } }
class Child extends Parent {
    static void hello() { System.out.println("Child"); }   // hides, not overrides
}

Parent p = new Child();
p.hello();          // "Parent" — static dispatch, decided at compile time by declared type
Child.hello();      // "Child"
```

`static` methods belong to the **class**, not the object. There is no dynamic dispatch. Do not confuse this with overriding — see Stage 4.

### 4.2 Private methods are not overridden

If parent has `private void foo()` and child has `void foo()`, these are **two unrelated methods**. The parent's calls to `foo()` go to the parent's `foo()` — the child's is never reached through the parent. That is not overriding. Don't rely on it.

### 4.3 `final` methods cannot be overridden

```java
class Parent { final void validate() { ... } }
class Child extends Parent {
    @Override void validate() { ... }   // ❌ compile error
}
```

`final` on a method says "no subclass may change this behavior." Use it when correctness depends on the method's implementation (e.g. security checks). See §6.

### 4.4 `super.method()` — call the parent version

```java
class Car extends Vehicle {
    @Override
    public void move() {
        super.move();                    // run Vehicle's move()
        System.out.println("Car vrooms");
    }
}
```

Common pattern: extend, don't replace. `super.method()` is only valid inside an overriding method (or constructor via `super(...)`); you cannot call it from a static context.

---

## 5. `protected` — inherit-aware access

In Stage 2, `protected` was "package-private + subclasses." Now it matters: `protected` is the modifier that lets a **subclass in a different package** access a field or method.

```java
package com.fleet;

public class Vehicle {
    protected double speed;              // visible to subclasses anywhere
    private String vin;                  // not visible to subclasses

    public Vehicle(double speed) { this.speed = speed; }
}

package com.dealer;

import com.fleet.Vehicle;

public class Car extends Vehicle {
    public Car(double speed) { super(speed); }

    public void turbo() {
        speed *= 2;                      // ✅ accessible — protected
        // vin = "123";                  // ❌ private — not accessible
    }
}
```

### When to use `protected`

`protected` **leaks state to every subclass**. It's the most dangerous modifier because:

- Every subclass (including ones in other packages, written by other teams) can mutate the field directly, bypassing any validation in the parent.
- You lose the control you carefully built in Stage 2.

**Guidance:**

| Use `protected` on… | Because |
|---------------------|---------|
| **Methods** the subclass is expected to call or override | Subclass needs the hook, but can't corrupt internal fields |
| **Fields** only when designed for subclass extension and documented as such | Rare. Prefer a `protected` accessor method or a `protected` setter with validation. |

```java
// Prefer this:
protected void setSpeedInternal(double speed) {
    if (speed < 0) throw new IllegalArgumentException("Speed");
    this.speed = speed;
}

// Over this:
protected double speed;     // subclass can set -5, no validation
```

**`protected` is a design commitment.** Once it's `protected`, you can't make it `private` without breaking subclasses. Treat it like `public` in terms of API stability.

---

## 6. `final` — three meanings, one per position

`final` means different things depending on where it appears:

| Position | Meaning | Example |
|----------|---------|---------|
| **Field** | Assignable once, then frozen | `private final String id;` (set in ctor) |
| **Method** | Cannot be overridden | `public final void validate()` |
| **Class** | Cannot be extended | `public final class Money` |

### `final` field (recap from Stage 2)

```java
public class Money {
    private final long cents;            // must be set in every constructor, then frozen
    public Money(long cents) { this.cents = cents; }
}
```

Note: `final` freezes the **reference**, not the object — a `final List` still lets you `.add(...)`. You covered this in Stage 2.

### `final` method

```java
public class Account {
    public final boolean verifyPassword(String p) {
        // Security-critical — subclasses must not weaken this
        return hash(p).equals(storedHash);
    }
}
```

Use `final` on methods when the parent's behavior is **part of the class's contract** and overriding would break correctness (e.g. `Object.wait`, `Thread.start`, security checks). Overuse it and you cripple extension.

### `final` class

```java
public final class String { ... }              // JDK
public final class Money { ... }               // yours
```

`final class` = "no subclass." Common for **immutable value types**: if nobody can subclass, nobody can add mutable state, so immutability is guaranteed for every reference of that type. `String`, `Integer`, `LocalDate` are all `final`.

Counterpoint: `final class` blocks all extension. Don't `final` everything by reflex — `final` a class when its design **depends** on nobody extending it, or when it's a value type.

---

## 7. `Object` — the root

Every class in Java implicitly extends `java.lang.Object`. So **every** object inherits:

| Method | What it does | Override? |
|--------|--------------|:---------:|
| `toString()` | Textual representation | **Yes, almost always** |
| `equals(Object)` | Content equality | Yes, when it makes sense (Stage 7) |
| `hashCode()` | Hash value — must agree with `equals` | Yes, alongside `equals` |
| `getClass()` | The object's runtime class | No — `final` |
| `clone()` | Copy | Only with care — prefer copy constructors |
| `finalize()` | Cleanup | Deprecated — don't use |

### `toString()` — override this on every class that matters

Without an override, you get `ClassName@hashcode` (e.g. `com.myapp.Car@1b6d3586`) — useless in logs.

```java
public class Car extends Vehicle {
    private int doors;

    @Override
    public String toString() {
        return "Car{speed=" + getSpeed() + ", color=" + getColor() + ", doors=" + doors + "}";
    }
}
```

Now `System.out.println(car)` and string concatenation `"" + car` both call `toString()` automatically. Debug output stops being garbage.

Later in Stage 7 you'll override `equals` and `hashCode` properly, and Java 16+ gives you `record` which generates all three.

---

## 8. When inheritance is **wrong**: "is-a" vs "has-a"

`extends` says **"is-a"**. Only use it when the subclass genuinely is a specialized form of the parent, and **everywhere the parent is used, the subclass works correctly** (Liskov Substitution Principle).

**"has-a"** means the class *uses* or *contains* another class. That's a **field**, not inheritance.

### The `Square extends Rectangle` disaster

Everyone's first instinct:

```java
public class Rectangle {
    protected int width, height;
    public void setWidth(int w)  { width = w; }
    public void setHeight(int h) { height = h; }
    public int area() { return width * height; }
}

public class Square extends Rectangle {
    @Override public void setWidth(int w)  { width = height = w; }
    @Override public void setHeight(int h) { width = height = h; }
}
```

A square *is* a rectangle — right? Watch:

```java
void expand(Rectangle r) {
    r.setWidth(5);
    r.setHeight(10);
    assert r.area() == 50;         // a rectangle with width 5, height 10 → 50
}

expand(new Rectangle());           // ✅ area = 50
expand(new Square());              // 💥 area = 100 — the square forced width = height = 10
```

Any code written against `Rectangle` silently **breaks** when handed a `Square`. That's a Liskov violation. **`Square` should not extend `Rectangle`.** It should be its own type, or both should share a `Shape` interface/abstract class with no `setWidth`/`setHeight` — just `area()` and `perimeter()`.

### The is-a test, in practice

Before you type `extends`, ask:

1. **Is every instance of the child also a valid instance of the parent?** Not "kind of" — genuinely.
2. **Can the child honor every contract of the parent?** All invariants, all public method semantics.
3. **If someone replaces a parent reference with a child reference, does all existing code still work?**

If the answer to any is "no" or "not really," **do not extend**. Use composition.

### The classic wrong-inheritance cases

| Child extending parent | Why it's wrong |
|------------------------|----------------|
| `Stack extends ArrayList` | A stack is not "a list" — exposing `insert(int, e)` breaks LIFO. Use a field: `private List<T> items;` |
| `Square extends Rectangle` | See above. |
| `Circle extends Ellipse` | Enforcing "both radii equal" breaks `Ellipse.setRadiusX`. |
| `Employee extends Person` | Smells — an `Employee` *has-a* person record. Prefer a field. |
| `Manager extends Employee` | OK — a manager *is* an employee, and the employee contract holds. |

---

## 9. Composition over inheritance

**Composition** = "has-a" via a field. Often cleaner, more flexible, and immune to the fragile-base-class problem.

```java
// Inheritance — "Car extends Engine" is wrong: a car is not an engine.
// Composition — "Car has an Engine" is right.
public class Car {
    private final Engine engine;             // has-a
    private int speed;

    public Car(Engine engine) { this.engine = engine; }

    public void start() {
        engine.ignite();
        System.out.println("Car ready");
    }
}
```

**Advantages of composition:**

- You can change the part at runtime (`car.setEngine(new TurboEngine())`) — inheritance is fixed at compile time.
- No exposed internals — you see only the part's public API.
- No fragile-base-class problem — changing `Engine` doesn't silently change `Car`'s behavior through inherited methods.
- Multiple behaviors — a `Duck` can `has-a` `Flying` behavior and `has-a` `Swimming` behavior. A class can only **extend one parent**.

### When to use each

| Use **inheritance** when… | Use **composition** when… |
|---------------------------|---------------------------|
| The child genuinely **is-a** specialized parent | The child **has-a** / **uses-a** other object |
| The parent is **designed** for extension (documented, `protected` hooks) | The other class is a utility or part |
| You want **polymorphism through the parent** (Stage 4) | You want to **replace** the part at runtime |
| Substitution always works (LSP) | Substitution would break (Square/Rectangle) |

**Default to composition.** Reach for inheritance only when the is-a test passes *and* you need the substitutability (which is where Stage 4's polymorphism earns its keep).

---

## 10. The fragile base class problem

A subtle inheritance trap: **changing the parent can break subclasses you've never seen**, including ones in other packages and JARs.

```java
class Parent {
    public void addAll(List<String> items) {
        for (String item : items) add(item);
    }
    public void add(String item) { /* ... */ }
}

class Child extends Parent {
    private int count = 0;

    @Override
    public void add(String item) {
        super.add(item);
        count++;
    }
}
```

Now the parent author "optimizes" `addAll` to skip the per-item virtual call:

```java
class Parent {
    public void addAll(List<String> items) { /* copies directly, no add() call */ }
}
```

`Child.count` silently stops incrementing when `addAll` is used. **Nothing in `Child` changed.** This is the fragile base class problem — the parent's internal call patterns are part of the implicit contract with subclasses, and any change can break them.

Mitigations: `final` methods the parent doesn't want overridden, document "self-use" patterns, and prefer composition when the base class isn't under your control.

---

## 11. Common mistakes (inheritance edition)

1. **Forgetting `super(...)`** when the parent has no no-arg constructor → compile error. Add it explicitly.
2. **Putting `super(...)` after other statements** → compile error. It must be the **first** statement.
3. **Reducing visibility in an override** — parent `public` → child `protected` → compile error.
4. **Typoing an override** without `@Override` → new method, not an override, never called. **Always add `@Override`.**
5. **Calling an overridable method from a constructor** → child fields still at defaults. Prints `null`. (See §3.)
6. **Thinking `private` fields are "gone" from subclasses** — they're still in the object; just not accessible. Use inherited accessors.
7. **`Square extends Rectangle`** or `Stack extends ArrayList` — Liskov violations. Use composition.
8. **Using `protected` fields "so subclasses can access state"** — bypasses invariants. Prefer `protected` methods.
9. **Deep hierarchies** — `A → B → C → D → E` — a change at `A` ripples through five classes. Prefer shallow (2–3) and composition.
10. **Assuming `static` methods override** — they hide. `Parent p = new Child(); p.staticMethod()` calls `Parent`'s version.
11. **Overriding `equals`/`hashCode` inconsistently** — only override one and sets/maps break. (Stage 7.)
12. **Extending a class "to reuse a method"** — that's composition's job. Inherit for *substitutability*, not convenience.

---

## 12. Exercises

### Exercise A — `Vehicle` → `Car` / `Bike`

Create:

- `Vehicle` with `private double speed`, `private String color`. Constructor validates `speed >= 0`. Add `move()` that increments speed, `getSpeed()`, `getColor()`.
- `Car extends Vehicle` with an extra `int doors` field, own constructor calling `super(...)`, `getDoors()`, `@Override move()` that calls `super.move()` then prints `"Car vrooms"`.
- `Bike extends Vehicle` with an extra `boolean hasBasket` field, own constructor, `hasBasket()`, `@Override move()` that prints `"Bike glides"` (no `super.move()` — do you see why?). Wait — that would skip speed increment. Fix it either way and **comment** why.

In `main`, create one `Car` and one `Bike`, call `move()` twice each, print speeds.

<details><summary>Solution</summary>

```java
public class Vehicle {
    private double speed;
    private String color;

    public Vehicle(double speed, String color) {
        if (speed < 0) throw new IllegalArgumentException("Speed can't be negative");
        this.speed = speed;
        this.color = color;
    }

    public void move()       { speed += 1; }
    public double getSpeed() { return speed; }
    public String getColor() { return color; }
}

public class Car extends Vehicle {
    private int doors;

    public Car(double speed, String color, int doors) {
        super(speed, color);
        this.doors = doors;
    }

    public int getDoors() { return doors; }

    @Override
    public void move() {
        super.move();                       // keep speed increment
        System.out.println("Car vrooms");
    }
}

public class Bike extends Vehicle {
    private boolean hasBasket;

    public Bike(double speed, String color, boolean hasBasket) {
        super(speed, color);
        this.hasBasket = hasBasket;
    }

    public boolean hasBasket() { return hasBasket; }

    @Override
    public void move() {
        super.move();                       // MUST call super — otherwise speed never increments
        System.out.println("Bike glides");
    }
}

// main:
Car  c = new Car(0, "red", 4);
Bike b = new Bike(0, "blue", true);
c.move(); c.move();
b.move(); b.move();
System.out.println(c.getSpeed());   // 2
System.out.println(b.getSpeed());   // 2
```
</details>

---

### Exercise B — Predict the output

What does this program print, and why?

```java
class A {
    int x = init("A.x", 1);
    A() { System.out.println("A()"); }
    static int init(String label, int v) {
        System.out.println(label + " init");
        return v;
    }
}

class B extends A {
    int y = init("B.y", 2);
    B() { System.out.println("B()"); }
}

class C extends B {
    int z = init("C.z", 3);
    C() { System.out.println("C()"); }
}

new C();
```

<details><summary>Answer</summary>

```
A.x init
A()
B.y init
B()
C.z init
C()
```

Why: for `new C()`, Java initializes **top-down**:

1. `C()` runs → `super()` → `B()` runs → `super()` → `A()` runs → `super()` = `Object()` runs
2. `A`'s field initializer runs (`x = 1`) → then `A`'s constructor body prints `A()`
3. Back in `B` → field initializer `y = 2` → body prints `B()`
4. Back in `C` → field initializer `z = 3` → body prints `C()`

**The pattern:** each class's fields are initialized **immediately before** that class's constructor body runs. Not all at once at the start.
</details>

---

### Exercise C — Refactor copy-paste into a hierarchy

Two classes below duplicate logic. Extract a base class `Employee` and make `SalariedEmployee` and `HourlyEmployee` extend it. Enforce the same invariants in the base:

- `name` must not be blank
- `baseRate >= 0`
- Every subclass must have `monthlyPay()` — make it `abstract` for now? No — Stage 5 is where `abstract` lives. For now, make `monthlyPay()` a `protected` method in the base that returns `0` and override it in both subclasses.

```java
public class SalariedEmployee {
    private String name;
    private double salary;
    public SalariedEmployee(String name, double salary) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        if (salary < 0) throw new IllegalArgumentException("salary");
        this.name = name; this.salary = salary;
    }
    public String getName() { return name; }
    public double monthlyPay() { return salary; }
}

public class HourlyEmployee {
    private String name;
    private double rate;
    private double hours;
    public HourlyEmployee(String name, double rate, double hours) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        if (rate < 0 || hours < 0) throw new IllegalArgumentException("rate/hours");
        this.name = name; this.rate = rate; this.hours = hours;
    }
    public String getName() { return name; }
    public double monthlyPay() { return rate * hours; }
}
```

<details><summary>Solution</summary>

```java
public class Employee {
    private final String name;

    public Employee(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name required");
        this.name = name;
    }

    public String getName() { return name; }

    // Placeholder — Stage 5 will make this abstract.
    public double monthlyPay() { return 0; }
}

public class SalariedEmployee extends Employee {
    private final double salary;

    public SalariedEmployee(String name, double salary) {
        super(name);
        if (salary < 0) throw new IllegalArgumentException("Salary can't be negative");
        this.salary = salary;
    }

    @Override public double monthlyPay() { return salary; }
}

public class HourlyEmployee extends Employee {
    private final double rate;
    private final double hours;

    public HourlyEmployee(String name, double rate, double hours) {
        super(name);
        if (rate < 0 || hours < 0) throw new IllegalArgumentException("Rate/hours");
        this.rate = rate;
        this.hours = hours;
    }

    @Override public double monthlyPay() { return rate * hours; }
}
```

**Key points:**
- The `name` validation lives **once**, in the base.
- Subclass validations run *after* `super(...)` — the parent's invariant is established first.
- Fields are `final` — subclass constructors only assign after the parent completes.
</details>

---

### Exercise D — Fix the Liskov violation

Given the broken `Square extends Rectangle` in §8, redesign so existing `Rectangle`-using code remains correct while still supporting squares. Use **composition** (a `Square` is a `Rectangle` whose sides are always equal — model it as a `Rectangle` field or via a shared base). Justify your choice in a comment.

<details><summary>Solution (one valid design)</summary>

```java
// Shared base — only what's common and safe to share.
public abstract class Shape {
    public abstract int area();
    public abstract int perimeter();
}

public class Rectangle extends Shape {
    private int width, height;

    public Rectangle(int width, int height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException();
        this.width = width; this.height = height;
    }

    public void setWidth(int w)  { if (w <= 0) throw new IllegalArgumentException(); width  = w; }
    public void setHeight(int h) { if (h <= 0) throw new IllegalArgumentException(); height = h; }
    public int  getWidth()  { return width; }
    public int  getHeight() { return height; }

    @Override public int area()      { return width * height; }
    @Override public int perimeter() { return 2 * (width + height); }
}

public class Square extends Shape {
    private final int side;

    public Square(int side) {
        if (side <= 0) throw new IllegalArgumentException();
        this.side = side;
    }

    public int getSide() { return side; }

    @Override public int area()      { return side * side; }
    @Override public int perimeter() { return 4 * side; }
}
```

**Why this works:** `Square` is **not** a `Rectangle` — it's a distinct `Shape`. No code that manipulates `Rectangle.setWidth`/`setHeight` can ever be handed a `Square`, so the width/height contract cannot be violated. The two types share only what's genuinely common (`area`, `perimeter`).

Composition would also work (`Square` *has-a* `Rectangle` of equal sides), but a shared `Shape` base is simpler here because there's no behavior to reuse — only a contract.
</details>

---

### Exercise E — Predict the override behavior

```java
class Parent {
    public void greet() { System.out.println("Parent.greet"); }
    public static void hello() { System.out.println("Parent.hello"); }
    private void secret() { System.out.println("Parent.secret"); }
    public void callSecret() { secret(); }
}

class Child extends Parent {
    @Override
    public void greet() { System.out.println("Child.greet"); }
    public static void hello() { System.out.println("Child.hello"); }
    public void secret() { System.out.println("Child.secret"); }    // note: NOT @Override
}

Parent p = new Child();
p.greet();        // ?
p.hello();        // ?
p.callSecret();   // ?
((Child) p).secret();   // ?
```

<details><summary>Answer</summary>

```
Child.greet          → greet is overridden (virtual dispatch on the object)
Parent.hello         → static dispatch by declared type Parent
Parent.secret        → secret is private in Parent — the Child's `secret` is a
                       different method, not an override; Parent.secret() calls Parent's own
Child.secret         → direct call on Child reference — gets Child's method
```

**Lesson:** `@Override` would have caught the `secret` mistake with a compile error. **Always add `@Override`.** Private methods are not overridden.
</details>

---

### Exercise F — `toString` override

Override `toString()` on your `Car` and `Bike` from Exercise A. Verify with `System.out.println(car)`. Bonus: make it include inherited fields via getters.

<details><summary>Solution</summary>

```java
// In Car:
@Override
public String toString() {
    return "Car{speed=" + getSpeed() + ", color=" + getColor() + ", doors=" + doors + "}";
}

// In Bike:
@Override
public String toString() {
    return "Bike{speed=" + getSpeed() + ", color=" + getColor() + ", hasBasket=" + hasBasket + "}";
}
```

Now `System.out.println(car)` prints the human-readable form instead of `Car@hash`. This works because `println(Object)` calls `String.valueOf(obj)` which calls `toString()`.
</details>

---

## 13. Self-check

Answer these without looking:

1. Which members are inherited? Which are **not**?
2. Constructors are not inherited — so how does a subclass initialize inherited state?
3. Why must `super(...)` be the first statement?
4. What happens at compile time if the parent has no no-arg constructor and the child doesn't call `super(args)`?
5. What's the order of execution for `new Child()` across fields, `super()`, and constructor bodies?
6. List the four rules an override must satisfy.
7. Why is `@Override` worth adding? What bug does it catch?
8. Why do `static` methods **hide** rather than override? What does that mean for dispatch?
9. What are `protected` and `final` each good for on methods? Why is `protected` on fields risky?
10. Why is `Square extends Rectangle` wrong? State the Liskov substitution principle in your own words.
11. What is **composition** and when is it better than inheritance? Give one example of each.
12. Why is calling an overridable method from a constructor dangerous?
13. Why might a subclass's override be forbidden even if signatures match? (Hint: `final`.)
14. `Object` is the root of everything — name three methods every object has and what they do.

---

## What's next

You now have:

- **Stage 1:** classes, objects, fields, constructors, methods, references
- **Stage 2:** private state, invariants, immutability, defensive copying
- **Stage 3:** inheritance, `super`, `@Override`, `final`, `protected`, is-a vs has-a, composition

Stage 3 gave you `@Override`. Stage 4 explains *why it works* — **polymorphism**, the mechanism that lets a method call on `Vehicle` actually run `Car.move()` at runtime. You'll see the dispatch table, upcasting and downcasting, `instanceof`, and the design payoff: writing code against `Animal` that works for `Dog`, `Cat`, and every future subtype you haven't written yet.

When you're ready, say **"Stage 4"** — I'll go just as deep: runtime dispatch, up/downcasting rules, `instanceof` with pattern matching, the cost of type-checking, and exercises where you refactor an `if (type == ...)` chain into a proper polymorphic hierarchy (the same refactor professionals do in code review every day).



<!-- SOURCE: s4.md -->
# File: s4.md

# File: /pragraming/javaCore/oop java/s4.md

# Stage 4 — Polymorphism, In Depth

Stage 3 taught you that `Car extends Vehicle` and `Car` can override `move()`. Stage 4 answers the question Stage 3 only hinted at: **why does it matter that a `Car` *is-a* `Vehicle`?** The answer is **polymorphism** — the ability to write one piece of code that works correctly for `Car`, `Bike`, and every future `Vehicle` subclass you haven't even thought of yet.

This stage is where inheritance stops being "code reuse" and becomes **design**. It's also where you'll see the most common professional refactor: replacing `if (type == X) ... else if (type == Y) ...` chains with a single polymorphic method call.

Two goals:

1. **Understand the mechanism** — how a call on a `Vehicle` reference actually runs `Car.move()` at runtime.
2. **Understand the payoff** — why this makes code **closed for modification, open for extension**.

---

## 1. The problem: type-checking chains

You have `Circle`, `Square`, `Rectangle` — all "shapes." A naive solution:

```java
public double areaOf(Object shape) {
    if (shape instanceof Circle c) {
        return Math.PI * c.radius() * c.radius();
    } else if (shape instanceof Square s) {
        return s.side() * s.side();
    } else if (shape instanceof Rectangle r) {
        return r.width() * r.height();
    } else {
        throw new IllegalArgumentException("Unknown shape");
    }
}
```

Look at what's wrong:

1. **Every new shape** requires **editing this method**. Add `Triangle` → modify `areaOf`, and every other method that switches on shape type. Scattered, error-prone.
2. **The type is rechecked** every call — slow, and full of casting.
3. **The logic is in the wrong place.** "How do I compute *my own* area?" belongs inside `Circle`. `areaOf` is a god method that knows everyone's private business.
4. **Compile-time coupling** — `areaOf` depends on every shape class. In a library, adding a shape forces every client to recompile.

Every shape here is a type. Every type already **knows** how to compute its own area. The fix is to let each shape answer `area()` itself, and let the caller just say `shape.area()` — regardless of which kind of shape it is.

That's polymorphism.

---

## 2. What polymorphism means

**Poly** (many) + **morph** (form). "One name, many forms." A method call looks the same at the call site, but which **implementation** runs depends on the **actual object**.

Java has three kinds — only one of them is "true" OOP polymorphism:

| Kind | What it is | Example | Resolved at |
|------|-----------|---------|-------------|
| **Subtype polymorphism** (dynamic) | Overriding — same method name, subclass provides its own implementation | `Animal.speak()` overridden by `Dog`, `Cat` | **Runtime** |
| **Ad-hoc polymorphism** (static) | Overloading — same method name, different parameter lists in the **same** class | `print(int)`, `print(String)` | **Compile time** |
| **Parametric polymorphism** | Generics — one code body works over any type | `List<T>`, `Comparator<T>` | Compile time + erased |

**When people say "polymorphism" in OOP context, they mean the first one.** It's the one Stage 3's inheritance makes possible, and the one this stage is about. Overloading gets a section too because it's the one that *looks* similar but behaves completely differently — and mixing them up causes real bugs.

---

## 3. Dynamic dispatch — the mechanism

Here's the code that trips up beginners:

```java
Vehicle v = new Car(0, "red", 4);   // variable type Vehicle, object type Car
v.move();                            // which move() runs?
```

**Answer: `Car.move()`**, because `v` *points to a `Car` object*. The **declared type** (`Vehicle`) is not what decides — the **runtime type** (`Car`) decides.

This is **dynamic dispatch**, **late binding**, or **virtual dispatch**. It works like this:

### The mental model (vtable)

Each class has a **method table** — a list of "for method X, call this implementation." Every object's memory includes a pointer to its class's table. A call `v.move()` at runtime:

1. Read `v`'s object header → find its class → find the method table
2. Look up `move()` in that table
3. Call the implementation found there

```
Vehicle's table:            Car's table:              Bike's table:
┌──────────────────┐       ┌──────────────────┐      ┌──────────────────┐
│ move → Veh.move  │       │ move → Car.move  │      │ move → Bike.move │
│ getSpeed → ...   │       │ getSpeed → ...   │      │ getSpeed → ...   │
└──────────────────┘       └──────────────────┘      └──────────────────┘
        ▲                          ▲                          ▲
        │                          │                          │
    [Vehicle]                  [Car]                      [Bike]
    (never really used)        (each object points here)
```

When you call `v.move()` on a `Car`, the JVM:

- Sees `v` points to a `Car` object → `Car`'s table → `Car.move` → runs `Car.move()`

**The compiler does NOT decide which `move` runs. It only emits "call `move()` on this object."** The JVM decides at runtime.

### Consequences

- **You don't need `if` statements.** Each object already knows what to do.
- **You can add subclasses without touching callers** — a new `Truck extends Vehicle` gets picked up automatically by every existing `v.move()` call.
- **What runs depends on the *object*, not the *variable*.** This is the one rule to remember.

### What is NOT dispatched dynamically

- **`private` methods** — not visible to subclasses, not overridable, so statically bound.
- **`static` methods** — belong to the class, not the object. **Hidden**, not overridden. Statically bound by *declared type*.
- **`final` methods** — cannot be overridden, so no dynamic choice. Statically bound.

If your "override" is any of the above, you don't have polymorphism — you have a bug. (Stage 3 already covered this for `static`; here it's the reason the bug is *visible*.)

---

## 4. Upcasting — safe, implicit, the whole point

**Upcasting** = using a subclass object through a superclass reference.

```java
Vehicle v = new Car(0, "red", 4);   // implicit upcast — Car is-a Vehicle, always safe
```

**Compile-time rule:** a subclass reference *can always* be assigned to a superclass variable. No cast required, no `instanceof`, no risk. The compiler trusts the is-a relationship.

**Runtime behavior:**

```java
v.move();             // Car.move()   — dynamic dispatch
v.getSpeed();         // Vehicle.getSpeed()   — not overridden in Car, so runs the parent's
v.getDoors();         // ❌ compile error — Vehicle has no getDoors
((Car) v).getDoors(); // ✅ after downcast
```

**This is the polymorphism payoff.** Because upcast is free, you can write:

```java
void startAll(List<Vehicle> vehicles) {
    for (Vehicle v : vehicles) {
        v.move();          // works for Car, Bike, Truck, … — no type checks
    }
}
```

`startAll` never names `Car` or `Bike`. It's written against `Vehicle`. Tomorrow you add `Bus extends Vehicle` — `startAll` works unchanged. That's **open for extension, closed for modification**.

### Upcasting in method parameters, returns, and collections

```java
// Parameter — accept anything that IS-A Vehicle
void park(Vehicle v) { ... }

// Return — return a Car, declare Vehicle
Vehicle build() { return new Car(0, "red", 4); }

// Collection — List<Vehicle> holds any subclass
List<Vehicle> fleet = new ArrayList<>();
fleet.add(new Car(0, "red", 4));
fleet.add(new Bike(0, "blue", true));
for (Vehicle v : fleet) v.move();   // dispatches per element
```

All four (variable, parameter, return, collection) are the same idea: **hold a superclass reference, call superclass methods, get subclass behavior**.

---

## 5. Downcasting — powerful, risky, needs a check

**Downcasting** = casting a superclass reference back to a subclass type. It's the **opposite** direction — and it is **not** safe automatically.

```java
Vehicle v = new Car(0, "red", 4);
Car c = (Car) v;          // ✅ works — v actually IS a Car
c.getDoors();             // 4

Vehicle b = new Bike(0, "blue", true);
Car c2 = (Car) b;         // 💥 ClassCastException at RUNTIME
```

The compiler only checks that `Car` is *a subtype of* `Vehicle` — that's syntactically legal. It cannot know what object `v` actually points to. **`ClassCastException` is a runtime exception**, and it's one of the most common bugs in polymorphic code.

**Rule:** cast **only after** verifying with `instanceof`.

---

## 6. `instanceof` — safe type-check before cast

`instanceof` checks the **runtime type** of an object:

```java
if (v instanceof Car) {
    Car c = (Car) v;      // safe — we know v is a Car
    c.getDoors();
}
```

### `instanceof` is subtype-aware

```java
Car c = new Car(0, "red", 4);
c instanceof Car      // true
c instanceof Vehicle  // true  — Car IS-A Vehicle
c instanceof Object   // true  — every object IS-A Object
c instanceof Bike     // false

Vehicle nullRef = null;
nullRef instanceof Car    // false  — null is never an instance of anything
nullRef instanceof Object // false  — ditto
```

`instanceof` returns `false` for `null` **without throwing**. That makes it a safe first check.

### Pattern matching (Java 16+) — the modern form

Since Java 16, you can combine the check and the cast in one step:

```java
if (v instanceof Car c) {      // if v is a Car, bind it to c (a Car)
    c.getDoors();              // no explicit cast needed
}
```

`c` is scoped to the **body** of the `if`. Cleaner, and impossible to forget the cast.

### `instanceof` in a chain — the smell to refactor

```java
double areaOf(Object shape) {
    if (shape instanceof Circle c)        return Math.PI * c.radius() * c.radius();
    if (shape instanceof Square s)        return s.side() * s.side();
    if (shape instanceof Rectangle r)     return r.width() * r.height();
    throw new IllegalArgumentException();
}
```

This **works** — but every new shape means editing this method and every other switch just like it. That's the very thing polymorphism was invented to avoid. We'll refactor this in Exercise B.

**When `instanceof` is legitimate:**

- **Type-safe equality** — implementing `equals(Object o)` needs `if (!(o instanceof Foo other)) return false;`
- **Coercing a `List` from a library** — `if (item instanceof Order) { ... }`
- **One-off handling of a rare subtype** — a specialized branch for one exceptional case
- **Guarded casts in generic code** — rare, but valid

**When `instanceof` is a smell:**

- **A chain over 2–3 branches, all on your own classes** — refactor to a polymorphic method on the base class.
- **The same chain appears in multiple methods** — the logic belongs on the types.
- **Every branch casts the value to a concrete class** — you want polymorphism, not type-checking.

### Naming of a refactor: "replace conditional with polymorphism"

This is the professional refactor name. If `instanceof` grows into a switch over your own types, the fix is to move each branch into the class it branches on. Exercise B.

---

## 7. Overloading vs overriding — compile-time vs runtime

These two sound related but behave **completely differently**. Confusing them causes bugs. Let's nail it.

### Overriding — runtime, per-object

```java
class Vehicle { public void move() { System.out.println("Vehicle"); } }
class Car extends Vehicle {
    @Override public void move() { System.out.println("Car"); }
}

Vehicle v = new Car();
v.move();   // "Car"  — decided at RUNTIME by the object type
```

Same **name**, same **parameters**, **different class** (subclass). Decided at runtime. **This is polymorphism.**

### Overloading — compile-time, per-parameter-list

```java
class Printer {
    void print(int x)      { System.out.println("int"); }
    void print(String s)   { System.out.println("String"); }
    void print(int a, int b) { System.out.println("two ints"); }
}

Printer p = new Printer();
p.print(5);              // "int"
p.print("hi");           // "String"
p.print(1, 2);           // "two ints"
```

Same **name**, **different parameter lists**, **same class**. Decided at **compile time** based on the **declared types** of the arguments. **This is not polymorphism** — it's a convenience for the caller.

### The trick question — overload across a hierarchy

```java
class Animal {
    public void speak(Object o) { System.out.println("Animal.speak(Object)"); }
}
class Dog extends Animal {
    public void speak(String s) { System.out.println("Dog.speak(String)"); }
}

Animal a = new Dog();
a.speak("hello");        // what prints?
```

**Answer: `Animal.speak(Object)`.**

Why? The **compiler** chooses **which method to call** based on the **static (declared) type** of `a` (`Animal`) and the **static type of `"hello"`** (`String`). `Animal` has only `speak(Object)`, so `String` upcasts to `Object` — that's the chosen method. At runtime, `Dog` has `speak(String)`, but `Animal.speak(Object)` was never overridden, so `Dog.speak(String)` doesn't participate in dispatch. **The `Dog.speak(String)` method is essentially dead code from the caller's perspective.**

**Two lessons:**

1. **Overload resolution is a compile-time decision based on declared types.** Changing the runtime object doesn't change which overload is chosen.
2. **Don't overload on arguments of subtypes when subclasses might add overloads** — the result is surprising and hard to reason about. If you need runtime dispatch, **use overriding**.

### The classification card

| | Overloading | Overriding |
|---|-------------|------------|
| Class | Same class | Parent → child |
| Signature | Different parameter lists | Identical signature |
| Resolved | **Compile time** (declared types) | **Runtime** (object type) |
| Dispatch | Static | Dynamic |
| Polymorphism? | No — ad-hoc | **Yes** — subtype |
| `@Override`? | No | **Yes, always** |
| Return type | Can differ freely | Must be same or covariant |

---

## 8. Static methods are NOT polymorphic (the repeat)

This is worth repeating from Stage 3 because it's a **polymorphism** trap, not just an inheritance one:

```java
class Parent {
    static void hello() { System.out.println("Parent"); }
}
class Child extends Parent {
    static void hello() { System.out.println("Child"); }
}

Parent p = new Child();
p.hello();       // "Parent"   — static dispatch by DECLARED type
```

`static` methods are **resolved by declared type**, not runtime type. They have **no dynamic dispatch**. There is no vtable entry — the compiler emits "call `Parent.hello()`" literally. The object type of `p` is irrelevant. **Never** rely on a "static override" — there is no such thing.

**Rule:** if you want polymorphism, use **instance** methods. `static` is for utilities and constants.

---

## 9. The payoff — writing code for the future

Here's the design value, condensed into one example. Three shapes, one method:

```java
abstract? — no, Stage 5 — just concrete for now.
class Shape {
    public double area() { throw new UnsupportedOperationException("Subclass must override"); }
}
class Circle extends Shape { ... @Override public double area() { ... } }
class Square extends Shape { ... @Override public double area() { ... } }
class Rectangle extends Shape { ... @Override public double area() { ... } }

// One method, written against Shape:
public double totalArea(List<Shape> shapes) {
    double sum = 0;
    for (Shape s : shapes) sum += s.area();   // dispatch: Circle's, Square's, Rectangle's
    return sum;
}
```

Now add `Triangle`:

```java
class Triangle extends Shape {
    @Override public double area() { return 0.5 * base * height; }
}
```

`totalArea` **did not change.** Neither did any other code written against `Shape`. `Triangle` slots in.

**That's what "open for extension, closed for modification" means in practice.** You extended the system by adding a class — not by editing an `if`/`else`.

### Cost comparison

The `if (instanceof)` chain and the polymorphic call have the **same asymptotics** — O(1) per call. But:

- The `if` chain grows **O(N)** with the number of types (each new type adds a branch).
- The polymorphic call is **O(1)** per object — the object's class handles itself.
- The `if` chain **couples** every caller to every type.
- The polymorphic call **couples** each caller only to the base type.

That's a design win, not a performance win. **Polymorphism buys you decoupling.**

---

## 10. Polymorphism with interfaces — preview

Stage 5 covers interfaces fully, but one sentence now:

```java
interface Flyable { void fly(); }
class Bird implements Flyable { @Override public void fly() { ... } }
class Airplane implements Flyable { @Override public void fly() { ... } }

void takeOff(Flyable f) { f.fly(); }     // works for Bird AND Airplane
```

`Flyable` is the polymorphic type. `Bird` and `Airplane` share no superclass — only a capability. That's **interface polymorphism**, the most powerful form, because a class can implement **many** interfaces. **A class can only extend one superclass.** Stage 5 makes this the centerpiece.

---

## 11. Common mistakes (polymorphism edition)

1. **Forgetting that dispatch depends on the *object*, not the variable.** `Vehicle v = new Car()` — `v.move()` runs `Car.move()`. This is correct and is the whole point. If your code seems not to dispatch, check whether the method is `private`, `static`, or `final`.
2. **Casting without `instanceof` first** → `ClassCastException`. Always check.
3. **Relying on a `static` "override"** — `p.hello()` on `Parent p = new Child()` calls `Parent.hello()`. Statics don't dispatch.
4. **Overloading a subclass method that *looks* like an override** — `Dog.speak(String)` vs `Animal.speak(Object)`. The compiler resolves by **declared** parameter types. Usually dead code — remove it or make it a true override.
5. **Putting the `if (instanceof)` chain in every caller** — one refactor to a polymorphic method on the base class and all callers shrink.
6. **Return type mismatch on override** — `Vehicle.move()` returns `void`; `Car.move()` returns `int` → not an override → compile error (with `@Override`) or a silent new method without it.
7. **Reducing visibility** — parent `public move()`, child `protected move()` → compile error. **The class must be at least as visible as the parent's method.**
8. **Assuming `equals` is polymorphic by default** — the default `Object.equals` is `==`. Override it explicitly (Stage 7).
9. **Polymorphic methods on collections that mix types** — you write `void feed(Animal a)` but hold a `List<Dog>`; the `List` isn't a `List<Animal>` (see §12).
10. **Calling overridable methods from constructors** (Stage 3) — the child override runs before child fields are initialized. Polymorphism in the constructor is broken by design.

---

## 12. A brief note on generics and invariance

This surprises every Java learner, so a quick callout:

```java
List<Dog>  dogs  = new ArrayList<>();
List<Animal> animals = dogs;   // ❌ compile error
```

**`List<Dog>` is NOT a `List<Animal>`.** Generics are **invariant** by default. If it compiled, you could add a `Cat` to a `List<Animal>` that's actually a `List<Dog>` — and then `List<Dog>` would silently contain a `Cat`. Java prevents this at compile time by requiring you to opt in with **wildcards**:

```java
List<? extends Animal> animals = dogs;    // read-only — you can't add a Cat
```

But **arrays are covariant** (`Dog[]` IS-A `Animal[]`), which is the famous "array covariance bug" — the JVM raises `ArrayStoreException` at runtime. This asymmetry is worth knowing. **Generics are a full topic; I'll go deep in Stage 7.** For now, remember: **`List<Dog>` is not `List<Animal>`**, and use `List<? extends Animal>` when you only read.

---

## 13. Exercises

### Exercise A — Polymorphic `Animal` family

Create:

- `Animal` (concrete) with `private final String name`, constructor, `getName()`, and `public void speak()` that prints `name + " makes a sound"`.
- `Dog extends Animal`, overrides `speak()` → `name + " says woof"`.
- `Cat extends Animal`, overrides `speak()` → `name + " says meow"`.
- `Duck extends Animal`, overrides `speak()` → `name + " says quack"`.

In `main`:

1. Create one of each in an `Animal[]`.
2. Loop and call `speak()` — observe dispatch.
3. Upcast each into an `Animal` variable — call `speak()` again — same output.
4. Try `((Dog) animals[1]).speak()` where `animals[1]` is a `Cat` — observe the exception.
5. Fix (4) with `instanceof`.

<details><summary>Solution</summary>

```java
public class Animal {
    private final String name;
    public Animal(String name) { this.name = name; }
    public String getName() { return name; }
    public void speak() { System.out.println(name + " makes a sound"); }
}

public class Dog extends Animal {
    public Dog(String name) { super(name); }
    @Override public void speak() { System.out.println(getName() + " says woof"); }
}

public class Cat extends Animal {
    public Cat(String name) { super(name); }
    @Override public void speak() { System.out.println(getName() + " says meow"); }
}

public class Duck extends Animal {
    public Duck(String name) { super(name); }
    @Override public void speak() { System.out.println(getName() + " says quack"); }
}

// main:
Animal[] zoo = { new Dog("Rex"), new Cat("Luna"), new Duck("Donald") };

for (Animal a : zoo) a.speak();
// Rex says woof / Luna says meow / Donald says quack

// (4) unsafe downcast — throws ClassCastException
// ((Dog) zoo[1]).speak();        // 💥 zoo[1] is a Cat

// (5) safe with instanceof
if (zoo[1] instanceof Dog d) {
    d.speak();
} else {
    System.out.println("Not a dog");
}
```
</details>

---

### Exercise B — The classic refactor: replace conditional with polymorphism

Refactor this (using the shape classes already defined):

```java
class Circle    { public double radius; }
class Square    { public double side; }
class Rectangle { public double width, height; }

double areaOf(Object shape) {
    if (shape instanceof Circle c)        return Math.PI * c.radius * c.radius;
    else if (shape instanceof Square s)   return s.side * s.side;
    else if (shape instanceof Rectangle r) return r.width * r.height;
    else throw new IllegalArgumentException("Unknown shape");
}

double totalArea(Object[] shapes) {
    double sum = 0;
    for (Object s : shapes) sum += areaOf(s);
    return sum;
}
```

**Target:** introduce a `Shape` base class with `area()`, make the three shapes extend it and override `area()`, then rewrite `totalArea` to take `Shape[]`. Add a `Triangle` class afterward and verify **nothing** in `totalArea` changes.

Note: since Stage 5 hasn't happened yet, `Shape` must be a **concrete** class. Its `area()` should `throw new UnsupportedOperationException("Subclass must override")`. Stage 5 will turn this into `abstract`.

<details><summary>Solution</summary>

```java
public class Shape {
    // Stage 5 will make this abstract:
    public double area() {
        throw new UnsupportedOperationException("Subclass must override area()");
    }
}

public class Circle extends Shape {
    private final double radius;
    public Circle(double radius) { this.radius = radius; }
    @Override public double area() { return Math.PI * radius * radius; }
}

public class Square extends Shape {
    private final double side;
    public Square(double side) { this.side = side; }
    @Override public double area() { return side * side; }
}

public class Rectangle extends Shape {
    private final double width, height;
    public Rectangle(double width, double height) { this.width = width; this.height = height; }
    @Override public double area() { return width * height; }
}

// Later — added without touching totalArea:
public class Triangle extends Shape {
    private final double base, height;
    public Triangle(double base, double height) { this.base = base; this.height = height; }
    @Override public double area() { return 0.5 * base * height; }
}

// totalArea — one line, no type checks, open for extension:
public double totalArea(Shape[] shapes) {
    double sum = 0;
    for (Shape s : shapes) sum += s.area();   // dispatch to Circle/Square/Rectangle/Triangle
    return sum;
}

// Demo:
Shape[] all = {
    new Circle(1), new Square(2), new Rectangle(2, 3), new Triangle(4, 5)
};
System.out.println(totalArea(all));   // 3.14 + 4 + 6 + 10 = 23.14
```

**Key points:**
- Callers depend on **`Shape`** only, not on concrete subtypes.
- Adding `Triangle` required **no edits** to `totalArea`.
- Each shape owns its own `area()` — the logic lives with the data.
</details>

---

### Exercise C — Predict the output

```java
class A {
    void f(Object o) { System.out.println("A.f(Object)"); }
    void f(String s) { System.out.println("A.f(String)"); }
}
class B extends A {
    @Override void f(Object o) { System.out.println("B.f(Object)"); }
    void f(String s) { System.out.println("B.f(String)"); }   // NOT an override — overload
}

A a = new B();
a.f("hi");        // ?
a.f((Object) "hi"); // ?

B b = new B();
b.f("hi");        // ?
b.f((Object) "hi"); // ?
```

<details><summary>Answer</summary>

```
a.f("hi")          → B.f(Object)
a.f((Object) "hi") → B.f(Object)
b.f("hi")          → B.f(String)
b.f((Object) "hi") → B.f(Object)
```

**Explanation:** Overload resolution is a **compile-time** decision based on the **declared type** of the reference and arguments.

- `a` is declared `A`. `A` has `f(Object)` and `f(String)`. `"hi"` has static type `String` → compiler picks `A.f(String)`. **But** at runtime, `A.f(String)` is not overridden (only `A.f(Object)` is overridden by `B`). So the runtime call dispatches to... wait — this is subtle. `A.f(String)` **is not overridden** because `B.f(String)` has a *different* signature from `B.f(Object)` — they're different methods. The compiler emits `invokevirtual A.f(String)`, and since `B` doesn't override `A.f(String)`, the dispatch resolves back to `A.f(String)`. **Actually the correct answer is `A.f(String)`.**

Let me redo this carefully.

`A a = new B();`

- `a.f("hi")`: compiler sees `a` as `A`, arg is `String` → picks `A.f(String)`. At runtime, does `B` override `A.f(String)`? No — `B` declares `f(String)` but that's a **different method** than `A.f(Object)`. **Does it override `A.f(String)`?** `A.f(String)` exists, and `B.f(String)` has the same signature (same name, same params) → **yes, `B.f(String)` DOES override `A.f(String)`!** I had this wrong.

Let me re-examine:

- `A` has `f(Object)` and `f(String)` — two distinct methods in `A`.
- `B` has `f(Object)` (overrides `A.f(Object)` — same signature) and `f(String)` (overrides `A.f(String)` — same signature).

So `B` overrides **both** methods of `A`. Then:

- `a.f("hi")` → compile picks `A.f(String)` → runtime dispatch → `B.f(String)` → **"B.f(String)"**
- `a.f((Object) "hi")` → compile picks `A.f(Object)` → runtime dispatch → `B.f(Object)` → **"B.f(Object)"**
- `b.f("hi")` → `B` has `f(String)` → **"B.f(String)"**
- `b.f((Object) "hi")` → `B` has `f(Object)` → **"B.f(Object)"**

So the correct outputs are:

```
a.f("hi")          → B.f(String)
a.f((Object) "hi") → B.f(Object)
b.f("hi")          → B.f(String)
b.f((Object) "hi") → B.f(Object)
```

**The lesson:** what you thought was "an overload in the child" is actually a **second override** — because `A` already had `f(String)`. `B.f(String)` overrides `A.f(String)` normally. **Overload vs override depends on what signatures already exist in the parent.**

This is exactly why you should not add overloads in subclasses — the mental model gets confusing fast, and the parent's overloads silently participate in dispatch. Keep overloads and overrides in separate conceptual buckets.
</details>

---

### Exercise D — Safe downcasting

You have a list of `Animal`. Some are `Dog`s, some `Cat`s, some other animals. Write a method `feedAll(List<Animal> animals)` that:

- For a `Dog`, calls a `Dog`-only method `fetch()`.
- For a `Cat`, calls a `Cat`-only method `purr()`.
- For any other `Animal`, calls `speak()`.

Then **explain in a comment** why this design is a smell, and what polymorphic alternative you'd use in a larger codebase (hint: Stage 5's interfaces).

<details><summary>Solution</summary>

```java
public void feedAll(List<Animal> animals) {
    for (Animal a : animals) {
        if (a instanceof Dog d) {
            d.fetch();
        } else if (a instanceof Cat c) {
            c.purr();
        } else {
            a.speak();
        }
    }
}

/*
Smell: every new Animal subtype that needs special handling requires editing feedAll.
The logic is centralized on one method that keeps growing — coupling every subtype to
this method.

Alternative (Stage 5): define interfaces. E.g. Fetchable { void fetch(); },
Purrable { void purr(); }, and let feedAll just call a polymorphic "reactToFeeding()"
method on Animal. If subtypes genuinely need "fetch vs purr", put the behavior on the
type (e.g. Animal.fetch() default no-op) and override where it makes sense.
*/
```
</details>

---

### Exercise E — static vs instance dispatch

```java
class Vehicle {
    public void move()     { System.out.println("Vehicle.move"); }
    public static void info() { System.out.println("Vehicle.info"); }
}
class Car extends Vehicle {
    @Override public void move() { System.out.println("Car.move"); }
    public static void info() { System.out.println("Car.info"); }
}

Vehicle v = new Car();
v.move();       // ?
v.info();       // ?  — or is it a compile error?

Car c = new Car();
c.info();       // ?
```

<details><summary>Answer</summary>

```
v.move()   → Car.move     (dynamic dispatch — overriding)
v.info()   → Vehicle.info (static dispatch by declared type — hiding, NOT overriding)
c.info()   → Car.info     (declared type Car, so Car's static is called)
```

**Lesson:** `static` methods do not participate in dynamic dispatch. `v.info()` calls `Vehicle.info()` because the **compiler** binds the call to `Vehicle` based on `v`'s declared type. You cannot make polymorphism work with `static`.
</details>

---

### Exercise F — Polymorphic parameters and returns

Write a class `Zoo` that:

- Holds a `private final List<Animal> animals` (defensive copy in the constructor and getter — Stage 2).
- `add(Animal a)` — polymorphic parameter.
- `makeAllSpeak()` — loops and calls `speak()`.
- `loudest()` — returns the "loudest" animal — for simplicity, return the first `Dog` in the list, or the first `Animal` if none is a `Dog`. Return type is `Animal` — polymorphic return.

Use `instanceof` pattern matching to find the `Dog`.

<details><summary>Solution</summary>

```java
import java.util.ArrayList;
import java.util.List;

public class Zoo {
    private final List<Animal> animals;

    public Zoo(List<Animal> initial) {
        this.animals = new ArrayList<>(initial);   // defensive copy
    }

    public void add(Animal a) {                    // polymorphic parameter
        if (a != null) animals.add(a);
    }

    public List<Animal> getAnimals() {
        return new ArrayList<>(animals);           // copy out
    }

    public void makeAllSpeak() {
        for (Animal a : animals) a.speak();        // dynamic dispatch
    }

    public Animal loudest() {                      // polymorphic return
        for (Animal a : animals) {
            if (a instanceof Dog) return a;        // pattern match + upcast to Animal
        }
        return animals.isEmpty() ? null : animals.get(0);
    }
}
```
</details>

---

## 14. Self-check

Answer without looking:

1. What is **dynamic dispatch**? On what property of the object does it depend?
2. What is the difference between **upcasting** and **downcasting**? Which is safe, and why?
3. What is `@Override` for? Why is it critical to use it on overriding methods?
4. Name three member kinds that are **not** polymorphic (no dynamic dispatch).
5. What does `instanceof` return for `null`? For a superclass type?
6. Rewrite `if (x instanceof Foo) { Foo f = (Foo) x; ... }` using **pattern matching** (Java 16+).
7. When should you **not** use `instanceof`? What refactor replaces it?
8. What is the difference between **overloading** and **overriding**? Which is resolved at compile time, and on what basis?
9. Given `Animal a = new Dog(); a.speak();` — which class's `speak()` runs? Why?
10. Given `Parent p = new Child(); p.staticHello();` — which class's `hello()` runs? Why?
11. Name three things you can do with a polymorphic variable that you *cannot* do without one. (Hint: parameters, returns, collections.)
12. What is meant by "open for extension, closed for modification"? Give an example of a design that has this property and one that doesn't.
13. Why is `List<Dog>` not assignable to `List<Animal>`? What is the safe read-only alternative?
14. What is the difference between "hiding" a static method and "overriding" an instance method? What happens with `p.hello()` when `p` is declared as `Parent` but points to a `Child`?

---

## What's next

You now have all four pillars of OOP as **concrete mechanisms**:

- **Stage 1:** objects and references — the foundation
- **Stage 2:** encapsulation — invariant protection and defensive copying
- **Stage 3:** inheritance — is-a, `extends`, `super`, `@Override`, composition
- **Stage 4:** polymorphism — dynamic dispatch, up/downcasting, `instanceof`, the OO payoff

Stage 5 is where the final piece — **abstraction** — makes polymorphism even more powerful. Two tools:

- **`abstract` classes** — "this class is a category, not a thing." You **cannot** `new Shape()`. Subclasses must provide `area()`, or they too must be abstract.
- **`interfaces`** — "this class can do X." A class can implement **many** — `Duck implements Flyable, Swimmable`. This is **interface-based polymorphism**, the most powerful kind in Java, because a class can implement **many** interfaces (but extend only one class).

Stage 5 will go just as deep as Stages 3–4: `abstract` keyword rules, `default` methods, `sealed` classes (Java 17+), functional interfaces (`Function`, `Predicate`, `Runnable`), and exercises where you'll refactor Exercise D's `instanceof` chain into a proper **interface-based** design — the exact refactor a senior engineer does in code review.

When you're ready, say **"Stage 5"** — I'll go all-in on `abstract` classes, `interfaces`, `default`/`static`/`private` interface methods, `sealed`, and why **"program to an interface, not an implementation"** is the single most important design rule in Java.



<!-- SOURCE: s5.md -->
# File: s5.md

# File: /pragraming/javaCore/oop java/s5.md

# Stage 5 — Abstraction, In Depth

Stages 1–4 gave you the concrete machinery: objects, encapsulation, inheritance, dynamic dispatch. Stage 5 gives you the tool that makes polymorphic code **safe at compile time** — the ability to say *"this class cannot be instantiated"* and *"this class must provide this method"* so the compiler catches mistakes before your program even runs.

Two tools, one idea:

- **`abstract` classes** — a category that cannot be a thing. `Shape` is a category; `Circle` is a thing.
- **`interfaces`** — a capability that a thing can have. A `Duck` *can* fly and *can* swim.

They look similar, and beginners pick one by habit. This stage teaches the **real decision rule** — plus the `default`/`static`/`private` method evolution of interfaces, the **diamond problem**, `sealed` classes, and **"program to an interface, not an implementation"** — the single most important design rule in Java.

---

## 1. The smell this stage fixes

You already saw this in Stage 4, Exercise B — the placeholder abstract method:

```java
public class Shape {
    public double area() {
        throw new UnsupportedOperationException("Subclass must override area()");
    }
}
```

Three problems:

1. **You can write `new Shape()`** — a meaningless "shape with no area" exists and compiles.
2. **Nothing forces a subclass to override `area()`** — `class Blob extends Shape {}` compiles. `new Blob().area()` crashes at *runtime*, not compile time.
3. **The parent method is a lie** — its body is unreachable in practice, and its throw is a warning, not a guarantee.

`abstract` fixes all three. The compiler now says:

- `new Shape()` → **compile error**
- `class Blob extends Shape {}` without `area()` → **compile error**

**The whole point of abstraction is to move errors from runtime to compile time.**

---

## 2. Abstract classes — the mechanics

Add `abstract` to the **class** and to any **method** whose body is left to subclasses:

```java
public abstract class Shape {
    private final String name;

    protected Shape(String name) {         // constructor — yes, abstract classes have them
        this.name = name;
    }

    public String getName() { return name; }

    public abstract double area();          // no body — subclasses must implement

    public abstract double perimeter();     // ditto

    public void describe() {                // concrete method — shared by all subclasses
        System.out.printf("%s with area %.2f and perimeter %.2f%n",
                          name, area(), perimeter());
        // note: it CALLS area() and perimeter() — polymorphic dispatch (Stage 4)
    }
}
```

Subclasses either **implement every abstract method** — then they're concrete — or they **stay abstract** themselves:

```java
public class Circle extends Shape {
    private final double radius;
    public Circle(double radius) {
        super("Circle");
        if (radius <= 0) throw new IllegalArgumentException("radius");
        this.radius = radius;
    }
    @Override public double area()      { return Math.PI * radius * radius; }
    @Override public double perimeter() { return 2 * Math.PI * radius; }
}

public class Square extends Shape {
    private final double side;
    public Square(double side) {
        super("Square");
        if (side <= 0) throw new IllegalArgumentException("side");
        this.side = side;
    }
    @Override public double area()      { return side * side; }
    @Override public double perimeter() { return 4 * side; }
}
```

```java
Shape s = new Circle(2);
s.describe();                 // dispatches area()/perimeter() to Circle's versions
// Shape x = new Shape("x");  // ❌ compile error — cannot instantiate an abstract class
```

### Rules for `abstract` classes — memorize these

| Rule | Detail |
|------|--------|
| Cannot be instantiated | `new Shape()` is a compile error |
| **Can** have a constructor | Called by `super(...)` from subclasses. Runs for every subclass instance |
| **Can** have zero abstract methods | Legal, but unusual — use it as a "cannot instantiate" marker |
| Can have concrete fields, methods, static members | Everything a normal class has |
| Can be extended only once | Java is single-inheritance for classes |
| A subclass that doesn't implement all abstract methods **must itself be abstract** | Otherwise: compile error |

### Abstract methods — rules

```java
public abstract double area();
```

- Has **no body** — ends with `;`
- **Must** be `public` or `protected` — `private abstract` is contradictory (not inherited, can't be overridden)
- `final abstract` is contradictory (cannot override, must override) — compile error
- `static abstract` is contradictory (no `this`, can't dispatch) — compile error
- Can be **overridden with a concrete method** — the usual case
- Cannot be `abstract` if the class is not `abstract` — compile error

### Constructors in abstract classes — what they're for

Abstract classes **cannot be `new`ed**, but they still have constructors, and those constructors run **every time a subclass is instantiated**. They're how the abstract class establishes its own invariants (Stage 2) before the subclass adds its state.

```java
public abstract class Employee {
    private final String name;

    protected Employee(String name) {                 // called via super(...) from subclasses
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name required");
        this.name = name;
    }

    public String getName() { return name; }
    public abstract double monthlyPay();
}

public class SalariedEmployee extends Employee {
    private final double salary;
    public SalariedEmployee(String name, double salary) {
        super(name);                                   // Parent invariant first
        if (salary < 0) throw new IllegalArgumentException("salary");
        this.salary = salary;
    }
    @Override public double monthlyPay() { return salary; }
}
```

**Note:** the parent's validation (`name` required) runs **before** the child's validation — the superclass establishes its part of the state first. This is why `super(...)` must be the first statement (Stage 3).

### `describe()` calling abstract methods — the design payoff

Notice `Shape.describe()`:

```java
public void describe() {
    System.out.printf("%s with area %.2f%n", name, area());
}
```

`describe()` lives **once**, in `Shape`, and calls `area()` — which resolves via **dynamic dispatch** (Stage 4) to the subclass's version. This is **template method** pattern: the parent defines the algorithm skeleton; the subclasses fill in the varying pieces. You get **shared structure with per-subclass behavior** — a core abstraction pattern.

---

## 3. Interfaces — the mechanics

An **interface** declares a **contract**: names, parameter lists, return types — and (usually) no bodies.

```java
public interface Flyable {
    void fly();                       // implicitly public abstract
    double maxAltitude();             // same
}
```

```java
public class Bird extends Animal implements Flyable {
    public Bird(String name) { super(name); }

    @Override public void fly()           { System.out.println(getName() + " flaps"); }
    @Override public double maxAltitude() { return 500; }
}
```

### Rules for interfaces — memorize these

| Rule | Detail |
|------|--------|
| Cannot be instantiated | `new Flyable()` — compile error |
| **No constructors** | Unlike abstract classes — interfaces hold no instance state |
| **No instance fields** | Fields are implicitly `public static final` — constants only |
| **Methods are implicitly `public abstract`** | You can write `void fly();` without modifiers |
| **No private/protected instance methods** before Java 9 | (Private methods were added in Java 9 for helpers — §4.) |
| A class can **implement many** interfaces | `class Duck implements Flyable, Swimmable` — this is the superpower |
| An interface can **extend many** interfaces | `interface Amphibian extends Swimmer, Walker` |
| `default` methods allowed (Java 8+) | Provide a body; inherited by implementers |
| `static` methods allowed (Java 8+) | Belong to the interface; **not inherited** |
| `private` methods allowed (Java 9+) | Only callable from `default`/`static` methods in the same interface |

### Implementing multiple interfaces

```java
public interface Flyable   { void fly(); }
public interface Swimmable { void swim(); }

public class Duck extends Animal implements Flyable, Swimmable {
    public Duck(String name) { super(name); }
    @Override public void fly()  { System.out.println(getName() + " flies low"); }
    @Override public void swim() { System.out.println(getName() + " paddles"); }
}

// anywhere in code:
void exercise(Object o) {
    if (o instanceof Flyable f)  f.fly();
    if (o instanceof Swimmable s) s.swim();
}
```

`Duck` is an `Animal` (extends) **and** a `Flyable` **and** a `Swimmable` (implements). Interfaces give you **multiple inheritance of type** — the thing class inheritance is forbidden from doing. This is why "program to an interface" is so powerful: a method parameter typed `Flyable` accepts `Bird`, `Duck`, `Airplane`, `Drone` — any class, anywhere in your hierarchy, that declares the capability.

### Interface fields are constants

```java
public interface Physics {
    double GRAVITY = 9.81;            // implicitly public static final
    String APP_NAME = "MyApp";
}

// same as:
public static final double GRAVITY = 9.81;
```

Useful for constants that are naturally associated with a capability (e.g. `Comparator` has no constants but `Comparable`-like interfaces may). Don't abuse it as a "constant bucket" — that's a code smell. A plain `final class Constants` with a private constructor is clearer.

---

## 4. Interface evolution — Java 8 and 9

Before Java 8, interfaces were pure contracts: every method abstract, every implementer forced to implement everything. Adding a method to a published interface broke every implementer. Java 8 added **`default` methods** to evolve interfaces without breaking implementers. Java 9 added **`private` methods** to let those defaults share code.

### `default` methods — bodies in interfaces

```java
public interface Greeter {
    void greet();                                        // abstract — implementer must provide

    default void greetTwice() {                          // provided — implementers get it free
        greet();
        greet();
    }
}

public class FriendlyGreeter implements Greeter {
    @Override public void greet() { System.out.println("Hi!"); }
    // greetTwice() inherited — no need to implement
}

new FriendlyGreeter().greetTwice();       // Hi! Hi!
```

An implementer can **override** a `default` method if it wants different behavior.

**Use `default` when:** you're adding a method to a widely-implemented interface and don't want to force every implementer to change. **Don't** use `default` to hide the fact that a method *should* be abstract — if every sensible implementer will override it, make it abstract.

### `static` methods in interfaces — utility functions that belong to the interface

```java
public interface Comparator<T> {
    int compare(T a, T b);

    static <T extends Comparable<T>> Comparator<T> naturalOrder() { ... }
    // ...
}
```

Static methods belong to the **interface**, not to implementations. Call them as `Comparator.naturalOrder()`. They are **not inherited** by implementing classes — you cannot call `myClass.naturalOrder()`.

```java
public interface Flyable {
    void fly();
    static Flyable noOp() { return () -> {}; }        // factory-style helper
}

// usage:
Flyable f = Flyable.noOp();
```

### `private` methods in interfaces (Java 9+) — helpers for `default` methods

```java
public interface Logger {
    void log(String msg);

    default void logError(String msg) { logWithPrefix("ERROR", msg); }
    default void logWarn(String msg)  { logWithPrefix("WARN",  msg); }

    private void logWithPrefix(String level, String msg) {   // Java 9+
        log("[" + level + "] " + msg);
    }
}
```

`private` methods in interfaces are **not inherited** — they exist only as code-sharing helpers for `default` methods in the same interface. This keeps the interface's surface area clean while avoiding copy-paste between defaults.

### The full method-kind table for interfaces

| Kind | Syntax | Inherited? | Must implement? |
|------|--------|:----------:|:---------------:|
| Abstract | `void foo();` (implicit `public abstract`) | ✅ (as contract) | **Yes** |
| Default | `default void foo() { ... }` | ✅ (as implementation) | No (override optional) |
| Static | `static void foo() { ... }` | ❌ | — (call `Interface.foo()`) |
| Private | `private void foo() { ... }` | ❌ | — (helper for defaults) |

---

## 5. The diamond problem — and how Java solves it

Because classes can implement **multiple** interfaces, what happens when two interfaces have the same `default` method? The classic diamond:

```java
interface A { default void hello() { System.out.println("A"); } }
interface B { default void hello() { System.out.println("B"); } }

class C implements A, B { }        // ❌ compile error — which hello()?
```

**Java's rule:** if a class inherits the **same `default` method signature from two unrelated interfaces**, and neither overrides the other, the compiler **forces** the class to override it and say which one it means.

```java
class C implements A, B {
    @Override
    public void hello() {
        A.super.hello();           // explicitly choose A's version (or B's, or write your own)
    }
}
```

`Interface.super.method()` is the syntax for calling a specific super-interface's default method.

**If one interface extends the other**, the more specific one wins automatically:

```java
interface A { default void hello() { System.out.println("A"); } }
interface B extends A {
    @Override default void hello() { System.out.println("B"); }    // overrides A
}
class C implements A, B { }         // ✅ uses B.hello() — more specific
```

**If one method is abstract and one is default**, the **abstract** wins — the implementer must provide a body. (An interface cannot silently provide behavior where another requires it.)

**Compare to class inheritance:** Java deliberately forbids the *diamond* of *class* inheritance (C++ allows it and pays the price). Interfaces are allowed to diamond because the only inherited code is `default` methods, and those can be disambiguated explicitly.

---

## 6. Abstract class vs interface — the real decision rule

Every beginner asks "which one?" Here's the honest answer.

### The comparison

| | **Abstract class** | **Interface** |
|--|-------------------|---------------|
| Inheritance | Single (`extends` one) | Multiple (`implements` many) |
| Instance state | **Can have fields** | **No instance fields** (constants only) |
| Constructors | **Can have** | **None** |
| Method bodies | Concrete **and** abstract methods | Abstract, `default`, `static`, `private` (Java 9+) |
| `private`/`protected` members | **Yes** | No `protected`; `private` Java 9+ only for helpers |
| Evolution | Adding a method with a body is easy | Adding an abstract method breaks implementers; use `default` |
| Multiple inheritance of type | No | **Yes** |
| Typical use | Shared **state** + shared **logic** | Shared **contract** / capability |

### The decision rule — start here

> **Default to an interface.** Reach for an abstract class only when you need **shared instance state** or **shared non-trivial implementation** that must be inherited.

Concretely, ask:

1. **Do implementing types need shared fields?** → abstract class (interfaces have no instance state).
2. **Do they need to share real logic (not just a one-line default)?** → abstract class (template method), though `default` methods can sometimes suffice.
3. **Is this a capability that many unrelated classes might have?** → interface. `Comparable`, `Runnable`, `Serializable`, `Flyable`, `Payable` — capabilities.
4. **Do you want to model a *category* with a *contract*?** → abstract class or interface (often both: abstract class implements interface, and concrete classes extend the abstract class).

### Both, together — the mature design

The strongest structure in Java is **interface + abstract class + concrete subclasses**:

```java
// 1. Interface: the contract that clients depend on
public interface Shape {
    double area();
    double perimeter();
    default String describe() {
        return String.format("%s (area %.2f, perimeter %.2f)",
                             getClass().getSimpleName(), area(), perimeter());
    }
}

// 2. Abstract class: a partial implementation that removes duplication
public abstract class AbstractShape implements Shape {
    private final String name;
    protected AbstractShape(String name) { this.name = name; }
    public String getName() { return name; }
    // area() and perimeter() left abstract — subclasses must provide
}

// 3. Concrete classes: specific shapes
public class Circle extends AbstractShape {
    private final double radius;
    public Circle(double radius) { super("Circle"); this.radius = radius; }
    @Override public double area()      { return Math.PI * radius * radius; }
    @Override public double perimeter() { return 2 * Math.PI * radius; }
}
```

Callers hold `Shape` — they never depend on `AbstractShape` or `Circle`. Subclasses get the shared `name` field and constructor from `AbstractShape`. You get **contract independence** (interface) and **implementation reuse** (abstract class).

This is why the JDK is full of this pattern — `List` (interface) / `AbstractList` (abstract class) / `ArrayList` (concrete).

---

## 7. "Program to an interface, not an implementation"

This is **the** design rule. It's simple to say and hard to do consistently. Here's what it means in code:

### The smell

```java
// ❌ Variable typed as the concrete class
ArrayList<String> names = new ArrayList<>();
names.trimToSize();                        // ArrayList-specific method — now you depend on it
```

`trimToSize()` is `ArrayList`-only. Every place you call it is a place that breaks if you switch to `LinkedList` or `List.of()`. **You're married to `ArrayList`.**

### The fix

```java
// ✅ Variable typed as the interface
List<String> names = new ArrayList<>();
names.add("Ann");
names.size();
// no trimToSize() — because List doesn't have it; and that's the point
```

Now swap the implementation anytime:

```java
List<String> names = new ArrayList<>();
// or:
List<String> names = new LinkedList<>();
// or:
List<String> names = List.of("Ann", "Bob");   // immutable, no swap needed
```

**Nothing else in your code changes.**

### Apply the rule at every boundary

| Position | Good | Bad |
|----------|------|-----|
| Local variable | `List<Foo> list = new ArrayList<>()` | `ArrayList<Foo> list = new ArrayList<>()` |
| Parameter | `void process(Collection<Foo> items)` | `void process(ArrayList<Foo> items)` |
| Return type | `List<Foo> getItems()` | `ArrayList<Foo> getItems()` |
| Field | `private final Map<K,V> cache = new HashMap<>()` | `private final HashMap<K,V> cache = ...` |
| Field via interface | `private final Shape shape;` | `private final Circle shape;` |

### The justification — decoupling

`Shape` (interface) vs `Circle` (implementation) is not just naming. It's **what you can change without touching callers**:

- If callers hold `Shape`, you can swap `Circle` for `Ellipse` later. Callers unchanged.
- If callers hold `Circle`, they can call `Circle`-only methods, cast to `Circle`, and break if you swap.

The interface is the **narrowest possible contract** the caller needs. The implementation is a detail.

**Where NOT to over-apply it:** if a class genuinely has no interface, don't invent one just to "program to an interface." A `StringBuilder` has no useful interface (there is one, but it's overkill for `sb.append(...)`). Apply the rule when polymorphism is **needed** or **likely**, not reflexively.

---

## 8. Sealed classes and interfaces (Java 17+)

`sealed` lets you say: **"this type may only be extended by these specific classes."**

```java
public sealed interface Shape permits Circle, Square, Rectangle { }

public final class Circle implements Shape { ... }      // final
public final class Square implements Shape { ... }      // final
public final class Rectangle implements Shape { ... }   // final
```

Each permitted subclass must be exactly one of:

- **`final`** — nobody extends it
- **`sealed`** — it also restricts its own subtypes
- **`non-sealed`** — reopens extension to anyone

```java
public sealed class Shape permits Circle, Quadrilateral { }
public final class Circle extends Shape { }
public sealed class Quadrilateral extends Shape permits Square, Rectangle { }
public final class Square extends Quadrilateral { }
public final class Rectangle extends Quadrilateral { }
// public final class Pentagon extends Shape { }      // ❌ not in permits — compile error
```

### Why use `sealed`?

1. **Exhaustive `switch`** — the compiler knows all subtypes, so `switch` without a default compiles only if every case is covered.
2. **Domain modeling** — express "these are the **only** possible variants" (a state machine, an AST, a closed set of shapes).
3. **Subclass control** — guarantee nobody adds a rogue subtype that breaks your invariants.

```java
double area(Shape s) {
    return switch (s) {                     // Java 17+ pattern switch
        case Circle c    -> Math.PI * c.radius() * c.radius();
        case Square sq   -> sq.side() * sq.side();
        case Rectangle r -> r.width() * r.height();
        // no default — compiler requires all cases because Shape is sealed
    };
}
```

**When to use it:** you're writing a library and want to guarantee "closed" extension; you're building a state machine or an expression tree; you want exhaustive switches without a `default` that hides bugs.

**When not to:** you want callers to be able to add subtypes (a plugin system, a user-implemented interface). Then a plain interface is right.

---

## 9. Functional interfaces — a peek

An interface with **exactly one abstract method** is a **functional interface**. These are the interfaces lambdas implement, and the JDK provides a standard set in `java.util.function`:

| Interface | Method | Meaning |
|-----------|--------|---------|
| `Runnable` | `void run()` | Something to do |
| `Supplier<T>` | `T get()` | Provide a value |
| `Consumer<T>` | `void accept(T t)` | Do something with a value |
| `Function<T,R>` | `R apply(T t)` | Transform T → R |
| `Predicate<T>` | `boolean test(T t)` | Test a value |
| `Comparator<T>` | `int compare(T a, T b)` | Order two values |

You can mark your own as `@FunctionalInterface` to get compiler checking:

```java
@FunctionalInterface
public interface Transformer {
    String transform(String input);
    // exactly one abstract method — so `input -> input.toUpperCase()` works
}

Transformer upper = String::toUpperCase;      // lambda / method reference (Stage 6)
System.out.println(upper.transform("hello"));  // HELLO
```

**This is why interfaces are the most powerful polymorphism type in Java.** A lambda is just an anonymous implementation of a functional interface. You get **behavior injection** — the ability to pass *logic* as an argument. We'll go deep in Stage 7; for now, recognize the shape: `interface with one abstract method = functional interface = can be implemented by a lambda`.

---

## 10. Common mistakes (abstraction edition)

1. **Calling `new` on an abstract class or interface** — compile error. Use a subclass or anonymous class.
2. **Subclass not implementing every abstract method** — compile error (unless the subclass is itself abstract).
3. **`abstract` on a non-abstract class method** — compile error. The **class** must be `abstract` if any of its methods is.
4. **`private abstract` / `final abstract` / `static abstract`** — all contradictions. Compile error.
5. **Putting instance fields in an interface** — impossible. Fields are implicitly `public static final`.
6. **Assuming interface methods are package-private** — they're implicitly `public abstract`. The compiler won't warn you; any implementer must be `public`.
7. **Diamond default collision** — two interfaces both have `default void foo()` → compile error unless the class overrides it. Use `A.super.foo()`.
8. **Trying to inherit a `static` interface method** — you can't. Call `InterfaceName.method()`.
9. **Adding an abstract method to a published interface** — breaks every existing implementer. Use `default` (Java 8+) or a new sub-interface.
10. **Using an interface only as a "constant bucket"** — that's a smell. Constants belong in a specific class or `final class Constants`.
11. **Program to implementation** — `ArrayList<String> x = ...` where `List<String>` would do. Swap later is painful.
12. **Over-abstracting** — every class doesn't need an interface. If there's no polymorphism need and no likely swap, keep it concrete. **YAGNI** (You Aren't Gonna Need It).
13. **Confusing `sealed` with `final`** — `sealed` allows *specific* subtypes; `final` forbids *all*. `non-sealed` reopens a sealed hierarchy.
14. **Making an abstract class when an interface would do** — remember the rule: **default to interface**; use abstract class only when you need instance state or significant shared implementation.

---

## 11. Exercises

### Exercise A — Abstract `Shape` (rework Stage 4)

Rework `Shape` as an **abstract class** with:

- `private final String name` and a `protected` constructor
- `public abstract double area()`
- `public abstract double perimeter()`
- `public void describe()` that uses `area()` and `perimeter()`
- `Circle` and `Rectangle` as concrete subclasses

Then show that `new Shape("x")` and a subclass that doesn't override `area()` both fail to compile.

<details><summary>Solution</summary>

```java
public abstract class Shape {
    private final String name;
    protected Shape(String name) { this.name = name; }
    public String getName() { return name; }
    public abstract double area();
    public abstract double perimeter();
    public void describe() {
        System.out.printf("%s: area=%.2f, perimeter=%.2f%n", name, area(), perimeter());
    }
}

public class Circle extends Shape {
    private final double r;
    public Circle(double r) {
        super("Circle");
        if (r <= 0) throw new IllegalArgumentException("radius");
        this.r = r;
    }
    @Override public double area()      { return Math.PI * r * r; }
    @Override public double perimeter() { return 2 * Math.PI * r; }
}

public class Rectangle extends Shape {
    private final double w, h;
    public Rectangle(double w, double h) {
        super("Rectangle");
        if (w <= 0 || h <= 0) throw new IllegalArgumentException("sides");
        this.w = w; this.h = h;
    }
    @Override public double area()      { return w * h; }
    @Override public double perimeter() { return 2 * (w + h); }
}

// Demonstrate:
Shape[] shapes = { new Circle(2), new Rectangle(3, 4) };
for (Shape s : shapes) s.describe();
```
</details>

---

### Exercise B — Interface-based payments

Define an interface `PaymentMethod` with `void pay(double amount)` and `String describe()`. Implement three classes: `CreditCard`, `PayPal`, `Bitcoin`, each storing an identifier (card number, email, wallet address) — no validation needed beyond non-blank.

Then write a `checkout(PaymentMethod method, double total)` method that pays and prints a receipt using `describe()`. Show that `checkout` never names any concrete payment class.

<details><summary>Solution</summary>

```java
public interface PaymentMethod {
    void pay(double amount);
    String describe();
}

public class CreditCard implements PaymentMethod {
    private final String last4;
    public CreditCard(String last4) {
        if (last4 == null || last4.isBlank()) throw new IllegalArgumentException("card");
        this.last4 = last4;
    }
    @Override public void pay(double amount) { System.out.printf("Charged $%.2f to card ****%s%n", amount, last4); }
    @Override public String describe() { return "CreditCard ****" + last4; }
}

public class PayPal implements PaymentMethod {
    private final String email;
    public PayPal(String email) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("email");
        this.email = email;
    }
    @Override public void pay(double amount) { System.out.printf("Sent $%.2f via PayPal to %s%n", amount, email); }
    @Override public String describe() { return "PayPal " + email; }
}

public class Bitcoin implements PaymentMethod {
    private final String address;
    public Bitcoin(String address) {
        if (address == null || address.isBlank()) throw new IllegalArgumentException("address");
        this.address = address;
    }
    @Override public void pay(double amount) { System.out.printf("Transferred $%.2f to BTC %s%n", amount, address); }
    @Override public String describe() { return "Bitcoin " + address.substring(0, 6) + "…"; }
}

// checkout only knows PaymentMethod — no concrete type named:
public void checkout(PaymentMethod method, double total) {
    System.out.println("Paying via " + method.describe());
    method.pay(total);
}

// usage:
checkout(new CreditCard("1234"), 42.50);
checkout(new PayPal("a@b.com"), 7.99);
```
</details>

---

### Exercise C — Default methods + diamond collision

Define:

- `interface A` with `default void hello()` that prints `"A"`.
- `interface B` with `default void hello()` that prints `"B"`.
- `class C implements A, B` — first show the **compile error**, then fix by overriding `hello()` to print `"C chose A:"` followed by `A.super.hello()`.

Then define `interface B2 extends A` that overrides `hello()` to print `"B2"`, and `class D implements A, B2` — show that `D` inherits `B2`'s version automatically (no compile error).

<details><summary>Solution</summary>

```java
interface A { default void hello() { System.out.println("A"); } }
interface B { default void hello() { System.out.println("B"); } }

// class C implements A, B { }              // ❌ compile error: inherits unrelated defaults

class C implements A, B {
    @Override public void hello() {
        System.out.println("C chose A:");
        A.super.hello();                    // explicitly pick A's default
    }
}

interface B2 extends A {
    @Override default void hello() { System.out.println("B2"); }   // more specific wins
}

class D implements A, B2 { }                // ✅ no error — B2.hello() is more specific

// Demo:
new C().hello();                            // "C chose A:" then "A"
new D().hello();                            // "B2"
```
</details>

---

### Exercise D — Sealed hierarchy + exhaustive switch

Define a `sealed interface Expr permits Num, Add` (Java 17+). `Num` has a `long value`. `Add` has `left` and `right` `Expr`. Write `long eval(Expr e)` using a `switch` expression with **no `default`** — the compiler must accept it because the hierarchy is sealed.

Then add a new `Mul` class in the `permits` list, add its `case`, and confirm `eval` still compiles without a `default`.

<details><summary>Solution</summary>

```java
public sealed interface Expr permits Num, Add, Mul { }

public record Num(long value) implements Expr { }

public record Add(Expr left, Expr right) implements Expr { }

public record Mul(Expr left, Expr right) implements Expr { }

// exhaustive switch — no default needed:
public long eval(Expr e) {
    return switch (e) {
        case Num n  -> n.value();
        case Add a  -> eval(a.left()) + eval(a.right());
        case Mul m  -> eval(m.left()) * eval(m.right());
    };
}

// Demo: (2 + 3) * 4 = 20
Expr e = new Mul(new Add(new Num(2), new Num(3)), new Num(4));
System.out.println(eval(e));      // 20
```

**Why no `default` compiles:** the compiler knows `Expr` is sealed and `permits` exactly `Num`, `Add`, `Mul`, so covering all three covers all possible values. If you forget one, the compiler **errors**. Add a fourth `Neg`, and `eval` fails to compile until you handle it — that's the entire point of `sealed`.
</details>

---

### Exercise E — Refactor `instanceof` to interfaces (the payoff)

Rework Stage 4's `feedAll` smell — a method with an `instanceof` chain — into an interface-based design:

```java
// Before:
void feedAll(List<Animal> animals) {
    for (Animal a : animals) {
        if (a instanceof Dog d)        d.fetch();
        else if (a instanceof Cat c)   c.purr();
        else                           a.speak();
    }
}
```

Define interfaces `Fetchable { void fetch(); }` and `Purrable { void purr(); }`. Make `Dog` implement `Fetchable`, `Cat` implement `Purrable`. Then rewrite `feedAll` **without** any `instanceof` — using capability interfaces.

Justify in a comment why this is more open for extension.

<details><summary>Solution</summary>

```java
public interface Fetchable { void fetch(); }
public interface Purrable  { void purr();  }

public class Dog extends Animal implements Fetchable {
    public Dog(String name) { super(name); }
    @Override public void speak() { System.out.println(getName() + " says woof"); }
    @Override public void fetch() { System.out.println(getName() + " fetches the ball"); }
}

public class Cat extends Animal implements Purrable {
    public Cat(String name) { super(name); }
    @Override public void speak() { System.out.println(getName() + " says meow"); }
    @Override public void purr()  { System.out.println(getName() + " purrs"); }
}

// No instanceof — three independent capability checks:
void feedAll(List<Animal> animals) {
    for (Animal a : animals) {
        a.speak();                                      // every animal speaks
        if (a instanceof Fetchable f) f.fetch();        // a capability it may have
        if (a instanceof Purrable p)  p.purr();         // another it may have
    }
}
```

**Why it's better:**
- Adding a new `Fetchable` type (say `Robot` — not even an `Animal`? You'd need a different list, but conceptually) requires no edits to `feedAll`.
- Adding a new capability (`Trainable`) means adding one interface + one `instanceof` check — a **local** change, not a rewrite.
- `feedAll` depends only on `Animal`, `Fetchable`, `Purrable` — no concrete classes.
- Capabilities compose: a `SuperDog` could implement **both** `Fetchable` and `Purrable`, and `feedAll` handles it correctly.

The remaining `instanceof` is **capability-based**, not **type-switch-based** — this is the "good" use (Stage 4 §6).
</details>

---

### Exercise F — Abstract vs interface decision

For each scenario, choose abstract class, interface, or both — and justify in one sentence:

1. A `Logger` with a `void log(String)` method; you expect `FileLogger`, `ConsoleLogger`, `NullLogger` to implement it. You may later add a `default void logError(...)`.
2. A `DatabaseConnection` that needs a `String url` field, a `boolean connected` field, shared `connect()`/`disconnect()` logic, and a subclass hook `query()`.
3. A `Comparable<T>`-like ordering contract — `int compareTo(T other)` — that many unrelated classes might implement.
4. A `Vehicle` hierarchy with a shared `speed` field and shared `move()` logic, plus `startEngine()` that every subclass must provide.
5. A `Shape` domain where the set of shapes is **closed** and you want exhaustive switches in code.

<details><summary>Answers</summary>

1. **Interface** — pure contract, no state; `default logError` works since Java 8.
2. **Abstract class** — needs fields (`url`, `connected`) and shared `connect`/`disconnect` logic, plus an abstract `query()`. Optionally **both**: a `Connection` interface for the contract, and `AbstractConnection` for the implementation.
3. **Interface** — capability across unrelated types; no state.
4. **Abstract class** — needs a `speed` field, shared `move()` behavior, and an abstract `startEngine()`. `Vehicle` cannot be instantiated; concrete subclasses like `Car` and `Bike` inherit the shared logic. Optionally an interface `Drivable` for capability.
5. **Sealed interface** (or sealed abstract class) — `sealed interface Shape permits ...`. Enables exhaustive `switch`. Use `sealed`, not a plain interface, because closure is required.
</details>

---

## 12. Self-check

Answer without looking:

1. What are the two keywords (`abstract`, `interface`) and what do they each forbid/allowed at construction and at compile time?
2. Can an abstract class have a constructor? Why, since it can't be instantiated?
3. What's a "placeholder abstract method" bug, and how does `abstract` fix it?
4. Why can't interface methods be `protected`? Why can interfaces have `private` methods (Java 9+)?
5. What's the difference between an interface method being `default` vs abstract? What breaks if you add an abstract method to a widely-used interface, and how does `default` solve it?
6. Explain the **diamond problem** for interfaces with `default` methods. How do you resolve it when two unrelated interfaces collide? What if one interface extends the other?
7. What's the decision rule between abstract class and interface? Give one scenario for each.
8. What does "program to an interface, not an implementation" mean? Give one code example of the bad version and the fix.
9. What is a **functional interface**? Name three from the JDK and their abstract methods.
10. What does `sealed` allow that `final` does not? What must each permitted subclass be?
11. Why does `switch` over a sealed type not need a `default`? What breaks if you add a new permitted subtype?
12. Can an interface extend another interface? Can it extend **many**? Can a class `extend` an abstract class **and** `implements` interfaces at once?
13. Given `interface A { default void x() {} }` and `interface B extends A { void x(); }` — what must a class implementing `B` do?
14. Why can a `default` method in an interface call `area()` (an abstract method) but not directly access an instance field?

---

## What's next

You now have **all four OOP pillars** as concrete machinery:

- **Stage 1:** classes, objects, references
- **Stage 2:** encapsulation, invariants, defensive copying
- **Stage 3:** inheritance, `super`, `@Override`, composition
- **Stage 4:** polymorphism, dynamic dispatch, up/downcasting
- **Stage 5:** abstraction, abstract classes, interfaces, `default`, `sealed`

Stage 6 starts **combining** these into real designs. You'll see:

- **Composition vs inheritance in depth** — not just as a rule, but a worked example (a `Stack` that doesn't extend `ArrayList`; a `Duck` that composes `Flyable` behavior).
- **Design patterns** — Strategy, Template Method, Factory, Observer, Decorator, Adapter — each a recipe for combining the four pillars.
- **Refactoring a messy `if`/`else` maze into a polymorphic hierarchy** — the exact exercise professionals do in code review.
- **Interfaces as seams** — how dependency injection, testing with fakes, and plugin systems fall out of "program to an interface."

When you're ready, say **"Stage 6"** — I'll show you how the four pillars combine into real, idiomatic Java designs, with before/after refactors and exercises where you turn a 60-line god method into a 3-class hierarchy that's actually easier to read.



<!-- SOURCE: s6.md -->
# File: s6.md

# File: /pragraming/javaCore/oop java/s6.md

# Stage 6 — Combining the Pillars: Composition, Patterns, and Seams

You have all four pillars as individual tools now:

- **Encapsulation** — private state, invariants (Stage 2)
- **Inheritance** — is-a, `extends`, `@Override` (Stage 3)
- **Polymorphism** — dynamic dispatch, upcasting (Stage 4)
- **Abstraction** — abstract classes and interfaces (Stage 5)

Real designs don't use one pillar at a time. They **combine** them. Stage 6 is about the combinations — specifically:

1. **Composition over inheritance** — the deeper version, with worked wrong-and-right examples.
2. **Design patterns** — recipes for combining pillars that keep reappearing in real code.
3. **Refactoring** — turning `instanceof` and `if/else` mazes into hierarchies.
4. **Interfaces as seams** — why dependency injection and testing fall out of "program to an interface."

The goal isn't to memorize patterns. It's to recognize **when the pillars are telling you to refactor** — and know the shape of the fix.

---

## 1. Composition over inheritance — the deeper version

Stage 3 introduced this. Now we go further, because **composition is the default for most design decisions**, and it's where most beginners under-deliver.

### The rule, restated

> **"Has-a" beats "is-a" whenever "is-a" would force you to expose or override behavior that doesn't belong.**

Inheritance is a **hard commitment**:
- The subclass inherits **all** non-private members of the parent — even the ones you don't want
- The subclass is **coupled** to the parent's implementation (fragile base class — Stage 3 §10)
- You can extend **one** parent only
- The relationship is **fixed at compile time** — no swapping at runtime

Composition is a **soft commitment**:
- The class holds a reference — you control **which** members are exposed
- No coupling to the part's internals — only its public API
- You can hold **as many parts** as you like
- The part can be **replaced at runtime** (swap a `CompactStrategy` for `AggressiveStrategy`)

### The classic wrong-inheritance — `Stack extends ArrayList`

```java
// ❌ WRONG — a stack is NOT a list
public class Stack<E> extends ArrayList<E> {
    public void push(E item) { add(item); }
    public E pop()           { return remove(size() - 1); }
    public E peek()          { return get(size() - 1); }
}
```

Why it's wrong:

```java
Stack<String> s = new Stack<>();
s.push("a"); s.push("b");
s.add(0, "x");           // ✅ compiles — inherited from ArrayList
// now the stack is ["x", "a", "b"] — "x" is at the bottom, not the top
// LIFO is broken. Anyone with an ArrayList reference can also do:
ArrayList<String> asList = s;
asList.remove(0);        // silently removes from the middle
```

The stack's invariant — **"only push and pop, LIFO"** — is destroyed by inherited methods. Any `ArrayList` operation on the object is legal, but only some make sense for a stack.

**Liskov**: a `Stack` is not substitutable for an `ArrayList` because callers expect a stack not to be an `ArrayList`. It doesn't hold. So don't inherit.

### The fix — composition

```java
// ✅ CORRECT — Stack has-a List, exposes only the stack operations
public class Stack<E> {
    private final List<E> items = new ArrayList<>();      // encapsulated — private

    public void push(E item) { items.add(item); }
    public E pop()           {
        if (items.isEmpty()) throw new IllegalStateException("empty");
        return items.remove(items.size() - 1);
    }
    public E peek()          {
        if (items.isEmpty()) throw new IllegalStateException("empty");
        return items.get(items.size() - 1);
    }
    public boolean isEmpty() { return items.isEmpty(); }
    public int size()        { return items.size(); }
    // Note: no add(int, E) — the class decides what its API is
}
```

Now:
- `add(0, x)` **doesn't exist** — the API is exactly what a stack should expose
- The internal `List` is `private` — nobody can bypass the stack operations
- The stack holds a reference — **the implementation could be a `LinkedList`, a ring buffer, or `ArrayDeque`** — callers never know
- The class can add stack-specific methods (`toArray()`, `drain()`) without worrying that a new `ArrayList` method would appear in its API

**This is the pattern for most "I have a collection / a part / a helper" cases.** Hold it; don't extend it. Expose only what your abstraction promises.

### Worked example — refactoring `ArrayList`-based class

Before (bad):

```java
public class ShoppingCart extends ArrayList<Product> {
    public double total() {
        double sum = 0;
        for (Product p : this) sum += p.getPrice();
        return sum;
    }
}
```

After (good):

```java
public class ShoppingCart {
    private final List<Product> items = new ArrayList<>();

    public void add(Product p)  { if (p != null) items.add(p); }
    public void remove(Product p) { items.remove(p); }
    public int  size()          { return items.size(); }
    public List<Product> items() { return List.copyOf(items); }   // read-only view
    public double total() {
        double sum = 0;
        for (Product p : items) sum += p.getPrice();
        return sum;
    }
}
```

Notice: no `set(int, Product)`, no `removeIf(...)`, no `subList(...)` — the caller sees **only** what a cart exposes. If you later add "must be a premium customer to add", there's exactly **one** place (`add`) that needs a rule.

### When **is** inheritance the right tool

| Inheritance is right when… | Composition is right when… |
|---------------------------|----------------------------|
| The child genuinely is-a specialized parent | The child has-a / uses-a part |
| The parent is **designed and documented for extension** (e.g., `AbstractList`) | The parent is a concrete class you can't change |
| You need substitutability (polymorphism through the parent) | You need to **swap** behavior at runtime |
| All parent methods make sense on the child | Only some parent methods make sense |
| The parent is stable — few changes expected | The parent may evolve |

**In the JDK**: `ArrayList extends AbstractList`, `String extends Object`, `LocalDate extends Object` — the working JDK examples of good inheritance are *narrow*. Most JDK "extension" is through interfaces, not class inheritance. That's a hint about how often you should reach for `extends`.

---

## 2. Delegation — the engine of composition

When you use composition, you often need to **delegate** calls to the part. The mechanics are simple, but worth seeing explicitly:

```java
public class CachedRepository implements Repository {
    private final Repository delegate;            // the "real" one
    private final Map<String, Data> cache = new HashMap<>();

    public CachedRepository(Repository delegate) { this.delegate = delegate; }

    @Override
    public Data find(String id) {
        if (cache.containsKey(id)) return cache.get(id);
        Data data = delegate.find(id);            // ← delegate call
        cache.put(id, data);
        return data;
    }
}
```

`CachedRepository` **has-a** `Repository` and forwards calls to it, adding caching on top. This is how most of the patterns below work.

**`this.delegate` vs `extends`** — the point is that `CachedRepository` doesn't need to know what kind of `Repository` it wraps. It could wrap a `FileRepository`, a `NetworkRepository`, or another `CachedRepository`. That's substitutability without inheritance.

---

## 3. Design patterns — what they are, and why they matter here

A **design pattern** is a named **recipe** for combining classes and interfaces to solve a recurring design problem. Patterns aren't new language features — they're **vocabulary**. When a colleague says "this is a Strategy," you immediately know the shape.

The GoF (Gang of Four) book lists 23. You'll see the same **5–7** over and over in Java code:

| Pattern | What it solves | Which pillars it uses |
|---------|----------------|-----------------------|
| **Strategy** | Swap an algorithm at runtime | Interface + composition |
| **Template Method** | Share an algorithm skeleton, vary the steps | Abstract class + overriding |
| **Factory** | Encapsulate object creation | Interface + polymorphism |
| **Observer** | Notify many listeners when something happens | Interface + composition |
| **Decorator** | Add behavior by wrapping | Interface + composition |
| **Adapter** | Make an incompatible interface work | Interface + composition |
| **Command** | Encapsulate a request as an object | Interface + composition |

You'll notice a theme: **most patterns are interfaces plus composition**. That's not a coincidence — patterns are how the pillars combine.

### 3.1 Strategy — swap algorithms

**Problem:** you have several algorithms for the same task. The client picks one. A switch/if-chain is the naive fix — but every new algorithm forces edits, and testing every combination is hard.

**Pattern:** define the algorithm as an interface; inject the choice.

```java
public interface Compressor {
    byte[] compress(byte[] input);
}

public class GzipCompressor implements Compressor {
    @Override public byte[] compress(byte[] input) { /* gzip */ return input; }
}
public class ZipCompressor implements Compressor {
    @Override public byte[] compress(byte[] input) { /* zip */ return input; }
}
public class NoCompressor implements Compressor {
    @Override public byte[] compress(byte[] input) { return input; }
}

public class FileSaver {
    private final Compressor compressor;

    public FileSaver(Compressor compressor) { this.compressor = compressor; }

    public void save(byte[] data) {
        byte[] out = compressor.compress(data);   // polymorphic — Strategy in action
        // write out
    }
}

// usage:
new FileSaver(new GzipCompressor()).save(data);
new FileSaver(new ZipCompressor()).save(data);
```

**Before (bad) — a switch inside the class:**

```java
public class FileSaver {
    public void save(byte[] data, String mode) {
        byte[] out;
        switch (mode) {
            case "gzip": out = gzip(data);    break;
            case "zip":  out = zip(data);     break;
            case "none": out = data;          break;
            default: throw new IllegalArgumentException(mode);
        }
        // ...
    }
}
```

The Strategy version is better because:
- **Each algorithm is its own class** — testable in isolation
- **`FileSaver` doesn't change** when you add `ZstdCompressor`
- **The choice is captured in an object**, so it can be stored, logged, serialized, injected

**When NOT to use Strategy:** if you have one algorithm and always will, a plain method is simpler. Don't pattern-up code that doesn't need it.

### 3.2 Template Method — share the skeleton, vary the steps

**Problem:** you have an algorithm where the **overall shape is the same** for every variant, but **specific steps differ**. Overriding individual steps feels natural.

**Pattern:** an abstract class defines the algorithm as a **concrete** method that calls abstract **hook** methods.

```java
public abstract class DataImporter {
    // Template method — the skeleton, concrete, final (see §5)
    public final void importData(String path) {
        String raw      = readFile(path);         // common
        List<Row> rows  = parse(raw);             // subclass
        validate(rows);                           // subclass — may be a no-op
        persist(rows);                            // common
    }

    protected String readFile(String path)  { /* common file logic */ return ""; }
    protected abstract List<Row> parse(String raw);
    protected void validate(List<Row> rows) { /* default: no-op */ }
    protected void persist(List<Row> rows)  { /* common DB logic */ }
}

public class CsvImporter extends DataImporter {
    @Override protected List<Row> parse(String raw)    { /* CSV parsing */ return List.of(); }
    @Override protected void validate(List<Row> rows)  { /* CSV-specific rules */ }
}

public class JsonImporter extends DataImporter {
    @Override protected List<Row> parse(String raw) { /* JSON parsing */ return List.of(); }
}
```

**How it differs from Strategy:**

| Strategy | Template Method |
|----------|-----------------|
| The **whole algorithm** is delegated to a strategy object | Only **specific steps** are delegated to subclasses |
| Composition: holds an interface | Inheritance: extends an abstract class |
| Behavior swapped **at runtime** | Behavior fixed **at compile time** (by the class) |
| Typically used when the algorithm varies widely | Used when the **skeleton** is shared and **steps** vary |

**Rule of thumb:** if you're writing `abstract void step1()`, `abstract void step2()`, and a concrete `run()` that calls them, you're doing Template Method. It's already in your toolbox — Stage 5's `Shape.describe()` is a mini Template Method.

### 3.3 Factory — encapsulate creation

**Problem:** `new ConcreteClass(...)` ties the caller to a concrete type. If which class gets created depends on config or runtime data, every call site becomes a conditional.

**Pattern:** a method (or class) that returns the **interface type**, hiding the concrete choice.

```java
public interface PaymentMethod {
    void pay(double amount);
}

public class CreditCard implements PaymentMethod { /* ... */ }
public class PayPal     implements PaymentMethod { /* ... */ }
public class Bitcoin    implements PaymentMethod { /* ... */ }

// Factory — one place that knows all the concrete classes
public final class PaymentMethods {
    private PaymentMethods() {}                     // utility — cannot instantiate

    public static PaymentMethod create(String type, String accountRef) {
        return switch (type) {
            case "card"    -> new CreditCard(accountRef);
            case "paypal"  -> new PayPal(accountRef);
            case "bitcoin" -> new Bitcoin(accountRef);
            default -> throw new IllegalArgumentException("Unknown payment type: " + type);
        };
    }
}
```

Caller:

```java
PaymentMethod method = PaymentMethods.create("paypal", "alice@example.com");
method.pay(42.00);    // caller never names PayPal
```

**Why it's better:**
- **Adding a new method** touches `PaymentMethods` (one file) — not every caller
- The caller depends on the **interface** — so testing swaps a fake without touching production code
- Default values, caching, pooling, and registration can live in the factory

**Factory method vs Simple factory vs Abstract factory** — names differ, but the principle is: **one place that owns creation**.

**When NOT to use Factory:** if the concrete type is stable and always the same, `new Foo()` is fine. Factory is for **polymorphic creation** — when the type is chosen from data, config, or the environment.

### 3.4 Observer — event notification

**Problem:** one object changes; many other objects need to know.

**Pattern:** the subject keeps a list of `Observer`s. On change, it calls a method on each.

```java
public interface OrderListener {
    void onOrderPlaced(Order order);
}

public class OrderService {
    private final List<OrderListener> listeners = new ArrayList<>();

    public void addListener(OrderListener l)    { if (l != null) listeners.add(l); }
    public void removeListener(OrderListener l) { listeners.remove(l); }

    public void placeOrder(Order order) {
        // ... core logic ...
        for (OrderListener l : listeners) l.onOrderPlaced(order);   // notify all — polymorphic
    }
}

public class EmailNotifier implements OrderListener {
    @Override public void onOrderPlaced(Order order) { /* send email */ }
}

public class InventoryUpdater implements OrderListener {
    @Override public void onOrderPlaced(Order order) { /* decrement stock */ }
}

// wiring:
OrderService service = new OrderService();
service.addListener(new EmailNotifier());
service.addListener(new InventoryUpdater());
service.placeOrder(order);                        // both listeners fire
```

**Why it's better than hard-coded calls:**
- **Adding a listener** (e.g., `AnalyticsLogger`) requires **no change** to `OrderService`
- `OrderService` depends only on `OrderListener` — not on `EmailNotifier` or `InventoryUpdater`
- Listeners can be added and removed at runtime (event-driven systems)

**Downsides to know:** the order of listeners is fragile, exceptions in one listener can break the loop (wrap them), and debugging "what called this?" becomes harder. Use deliberately.

### 3.5 Decorator — add behavior by wrapping

**Problem:** you want to add behavior (logging, caching, compression, validation) to an object **without modifying its class** and **without inheritance explosion** (every combination of features becomes its own subclass).

**Pattern:** a decorator is a class that **implements the same interface** as the object it wraps, holds a reference to it, and forwards calls while adding behavior.

```java
public interface TextWriter {
    void write(String text);
}

public class FileWriter implements TextWriter {
    @Override public void write(String text) { /* write to file */ }
}

// Decorator — implements the same interface, wraps another TextWriter
public class UpperCaseWriter implements TextWriter {
    private final TextWriter delegate;
    public UpperCaseWriter(TextWriter delegate) { this.delegate = delegate; }
    @Override public void write(String text) { delegate.write(text.toUpperCase()); }
}

public class LoggingWriter implements TextWriter {
    private final TextWriter delegate;
    public LoggingWriter(TextWriter delegate) { this.delegate = delegate; }
    @Override public void write(String text) {
        System.out.println("[log] writing " + text.length() + " chars");
        delegate.write(text);
    }
}
```

Usage:

```java
TextWriter w = new LoggingWriter(new UpperCaseWriter(new FileWriter()));
w.write("hello");     // logs, uppercases, then writes
```

**Why it's better than inheritance:**
- You can **compose** features: `Logging(UpperCase(File))` — 3 decorators, but **2^3 = 8 combinations** would each be a subclass in the inheritance version
- Features are added **without modifying `FileWriter`**
- Features can be added **conditionally at runtime**

**This is the same idea as Java's `java.io`** — `BufferedInputStream` wraps `InputStream`, `GZIPInputStream` wraps another stream. That's why `new DataInputStream(new BufferedInputStream(new FileInputStream(...)))` looks like that.

**Decorator vs Inheritance:** decorator is "has-a same-interface" — the classic composition-over-inheritance shape.

### 3.6 Adapter — convert interface

**Problem:** you have an existing class you need to use, but its interface doesn't match what the caller expects.

**Pattern:** an adapter class implements the expected interface, holds the old class, and translates.

```java
// Existing, incompatible class
public class LegacySmsSender {
    public void sendText(String phone, String body) { /* ... */ }
}

// What your code expects
public interface Notifier {
    void notify(String recipient, String message);
}

// Adapter — makes LegacySmsSender usable as a Notifier
public class SmsNotifierAdapter implements Notifier {
    private final LegacySmsSender sender;
    public SmsNotifierAdapter(LegacySmsSender sender) { this.sender = sender; }
    @Override public void notify(String recipient, String message) {
        sender.sendText(recipient, message);         // translate the call
    }
}
```

**Why it matters:** you don't rewrite `LegacySmsSender` (which is tested and in use elsewhere). You create a **thin seam** between the two worlds. In Java this is everywhere: `InputStreamReader` adapts a byte stream to a character stream; `Arrays.asList` adapts an array to a `List`.

### The pattern cheat-sheet

| Intent | Pattern | Shape |
|--------|---------|-------|
| Swap an algorithm | **Strategy** | interface + field |
| Share algorithm skeleton, vary steps | **Template Method** | abstract class + `final` template method |
| Encapsulate creation | **Factory** | static method returning interface |
| Notify many listeners | **Observer** | interface + list |
| Add behavior by wrapping | **Decorator** | implements same interface, holds one |
| Convert interface | **Adapter** | implements expected interface, wraps actual |

---

## 4. Refactoring — the god method that becomes a hierarchy

The **most common** professional use of Stage 3–5 concepts is refactoring. A 60-line method with `if`/`else` and `instanceof` becomes a small hierarchy of cohesive classes. Here's a real shape:

### Before — a god method

```java
public double shippingCost(Order order) {
    double base;
    switch (order.getShippingType()) {
        case "standard": base = 5.00; break;
        case "express":  base = 15.00; break;
        case "overnight": base = 30.00; break;
        default: throw new IllegalArgumentException("Unknown shipping: " + order.getShippingType());
    }

    if (order.getWeight() > 10) base += 2.00 * (order.getWeight() - 10);
    if (order.isInternational()) base *= 1.5;
    if (order.isCustomerPremium()) base *= 0.85;
    return base;
}
```

Problems:
- Adding a new shipping type = edit `shippingCost`
- Testing a "premium + international + overnight" case means constructing a full `Order`
- The rules are tangled — `if` clauses can't be tested in isolation

### After — a small hierarchy

```java
public interface ShippingPolicy {
    double cost(Order order);          // contract — every policy computes cost
}

public abstract class BaseShippingPolicy implements ShippingPolicy {
    private final double flatFee;
    protected BaseShippingPolicy(double flatFee) { this.flatFee = flatFee; }

    @Override
    public final double cost(Order order) {              // Template Method (§3.2)
        double base = flatFee + weightSurcharge(order);
        return applyModifiers(base, order);
    }

    protected double weightSurcharge(Order order) {
        return order.getWeight() > 10 ? 2.00 * (order.getWeight() - 10) : 0;
    }

    protected double applyModifiers(double base, Order order) {
        if (order.isInternational()) base *= 1.5;
        if (order.isCustomerPremium()) base *= 0.85;
        return base;
    }
}

public class StandardShipping  extends BaseShippingPolicy { public StandardShipping()  { super(5.00); } }
public class ExpressShipping   extends BaseShippingPolicy { public ExpressShipping()   { super(15.00); } }
public class OvernightShipping extends BaseShippingPolicy { public OvernightShipping() { super(30.00); } }

// Factory (§3.3) — the one place that knows the type strings
public final class ShippingPolicies {
    private ShippingPolicies() {}
    public static ShippingPolicy forType(String type) {
        return switch (type) {
            case "standard"  -> new StandardShipping();
            case "express"   -> new ExpressShipping();
            case "overnight" -> new OvernightShipping();
            default -> throw new IllegalArgumentException(type);
        };
    }
}
```

The caller becomes:

```java
double cost = ShippingPolicies.forType(order.getShippingType()).cost(order);
```

### What changed

| Dimension | Before | After |
|-----------|--------|-------|
| Add a new shipping type | Edit `shippingCost` | Add one class + one factory line |
| Test weight rules | Full `Order` + switch on shipping | Test `weightSurcharge` in isolation |
| Rules visibility | Tangled in one method | Each rule is a named method |
| Interface for callers | Double-returning method | Polymorphic `ShippingPolicy` — mockable, swappable |

The behavior is identical; the **structure** changed. **This is what "using OOP" looks like in practice** — the pillars aren't decoration, they're **compressors for complexity**.

**Note:** the refactor used **three patterns at once**: Template Method (the `cost()` skeleton), Strategy (the injected policy), Factory (the type-string → policy mapping). That's normal. Patterns compose.

---

## 5. Interfaces as seams — DI and testing

A **seam** is a place where you can substitute a different implementation **without modifying production code**. Interfaces are the primary seam in Java. This is where the payoff compounds.

### The problem — no seam

```java
public class OrderService {
    private final EmailSender email = new GmailEmailSender();   // hard-wired

    public void place(Order order) {
        // ...save order...
        email.send(order.getCustomerEmail(), "Order placed");
    }
}
```

To test `place`, you need a real Gmail. To swap providers later, you edit `OrderService`. To run offline, nothing works.

### The fix — dependency injection through an interface

```java
public interface EmailSender {
    void send(String to, String body);
}

public class OrderService {
    private final EmailSender email;                       // interface, not a class

    public OrderService(EmailSender email) {               // injected
        this.email = email;
    }

    public void place(Order order) {
        // ...save order...
        email.send(order.getCustomerEmail(), "Order placed");
    }
}
```

**Production wiring:**

```java
OrderService service = new OrderService(new GmailEmailSender());
```

**Test wiring — a fake:**

```java
class FakeEmailSender implements EmailSender {
    final List<String> sent = new ArrayList<>();
    @Override public void send(String to, String body) { sent.add(to + ": " + body); }
}

@Test
void placeSendsEmail() {
    FakeEmailSender fake = new FakeEmailSender();
    OrderService service = new OrderService(fake);
    service.place(new Order("a@b.com"));
    assertEquals(1, fake.sent.size());                     // no Gmail, no network
}
```

This is the whole idea of **dependency injection (DI)**: the class receives its collaborators, doesn't create them. It works because:
- The **interface** is the seam
- The class is **programmed to the interface**, not the implementation
- The **caller chooses** which implementation to pass

### Spring and other DI frameworks

If you've heard "Spring is a DI framework" — that's literally what it is: a container that wires objects together from a config/annotation. Everything Spring gives you sits on top of the concepts you just read about. You can build the same wiring with `new` calls in `main` — the framework just automates it for large applications.

**How this relates to patterns:** almost every pattern you met above is an **injection point** —
- **Strategy** — inject the algorithm
- **Observer** — inject the listeners
- **Factory** — inject the creator
- **Decorator** — inject the wrapped object

Which is why "program to an interface" (Stage 5 §7) is the master rule. Interfaces are seams; seams are what make all of the above **compositional** and **testable**.

---

## 6. Common mistakes (patterns edition)

1. **Using a pattern where a function would do** — Strategy for one algorithm, Factory for a single `new`, Observer for one listener. Patterns add **indirection**; use them when indirection pays for itself.
2. **Inheritance for reuse** — `class MyService extends BaseService` when `BaseService` isn't designed for extension. Fragile base class (Stage 3 §10). Prefer composition.
3. **Strategy via `instanceof` inside the strategy** — the strategy interface exists but the implementation is another switch. You've added indirection without removing the conditional.
4. **Template Method with no `final`** — subclasses can override the skeleton and bypass the algorithm. The template method **should be `final`** unless you have a documented reason.
5. **Factory returning concrete types** — `public static CreditCard create(...) { return new CreditCard(...); }`. The whole point is to return the **interface**.
6. **Observer with no exception handling** — one listener throws and the others never fire. Wrap each call in try/catch or propagate deliberately.
7. **Decorator that breaks the interface** — a decorator that adds methods the interface doesn't declare. Then callers can't use them polymorphically; the wrapper is a one-off. Add the method to the interface (or a sub-interface) if the behavior is genuinely part of the contract.
8. **Adapter with business logic** — an adapter should **translate**, not decide. If the adapter has `if`/`else` on business state, it's become a class in its own right.
9. **Over-abstraction** — an interface for every class, a factory for every constructor, a strategy for every constant. Complexity without payoff. Add the seam when there is a **second implementation** or a **testing need**.
10. **God object with 15 injected collaborators** — if `OrderService` takes 12 constructor args, it's doing 12 jobs. Split it. DI makes the dependency tree **visible** — listen when it's screaming.
11. **Leaking concrete types from factory** — returning `ArrayList` from `createList()` instead of `List`. Callers will call `ArrayList`-specific methods and break the seam.
12. **Confusing Decorator and Adapter** — both wrap, but Decorator **preserves** the interface, Adapter **changes** it.

---

## 7. Exercises

### Exercise A — Refactor `extends` to composition

The class below exposes `ArrayList`'s full API and lets any caller break the cart invariant ("no duplicates, max 100 items"). Fix it with composition, exposing only `add`, `remove`, `size`, `items` (read-only), and `total`.

```java
public class ShoppingCart extends ArrayList<Product> {
    public double total() {
        double sum = 0;
        for (Product p : this) sum += p.getPrice();
        return sum;
    }
}
```

<details><summary>Solution</summary>

```java
import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {
    private final List<Product> items = new ArrayList<>();
    public static final int MAX_ITEMS = 100;

    public void add(Product p) {
        if (p == null) throw new IllegalArgumentException("product required");
        if (items.size() >= MAX_ITEMS)
            throw new IllegalStateException("Cart is full");
        if (items.contains(p)) return;                      // no duplicates
        items.add(p);
    }

    public void remove(Product p) { items.remove(p); }
    public int  size()            { return items.size(); }
    public List<Product> items()  { return List.copyOf(items); }   // read-only
    public double total() {
        double sum = 0;
        for (Product p : items) sum += p.getPrice();
        return sum;
    }
}
```

Now no caller can `add(0, product)`, `clear()`, or `set(3, other)` — the cart's rules hold.
</details>

---

### Exercise B — Strategy for tax calculation

Refactor a `TaxCalculator` that currently does:

```java
public double tax(double amount, String region) {
    switch (region) {
        case "US": return amount * 0.07;
        case "EU": return amount * 0.20;
        case "UK": return amount * 0.20;
        default: throw new IllegalArgumentException("Unknown region: " + region);
    }
}
```

into a `TaxPolicy` interface + concrete policies + a factory. `TaxCalculator` should take the policy in its constructor.

<details><summary>Solution</summary>

```java
public interface TaxPolicy {
    double tax(double amount);
    String region();
}

public class UsTaxPolicy implements TaxPolicy {
    @Override public double tax(double amount) { return amount * 0.07; }
    @Override public String region() { return "US"; }
}
public class EuTaxPolicy implements TaxPolicy {
    @Override public double tax(double amount) { return amount * 0.20; }
    @Override public String region() { return "EU"; }
}
public class UkTaxPolicy implements TaxPolicy {
    @Override public double tax(double amount) { return amount * 0.20; }
    @Override public String region() { return "UK"; }
}

public final class TaxPolicies {
    private TaxPolicies() {}
    public static TaxPolicy forRegion(String region) {
        return switch (region) {
            case "US" -> new UsTaxPolicy();
            case "EU" -> new EuTaxPolicy();
            case "UK" -> new UkTaxPolicy();
            default -> throw new IllegalArgumentException("Unknown region: " + region);
        };
    }
}

public class TaxCalculator {
    private final TaxPolicy policy;
    public TaxCalculator(TaxPolicy policy) { this.policy = policy; }

    public double tax(double amount) {
        if (amount < 0) throw new IllegalArgumentException("negative amount");
        return policy.tax(amount);
    }
}

// usage:
TaxCalculator calc = new TaxCalculator(TaxPolicies.forRegion("EU"));
System.out.println(calc.tax(100));    // 20.0
```
</details>

---

### Exercise C — Decorator for input

`Reader` has `String read()`. Write:

- `FileReader` — base implementation
- `TrimReader` — decorator that trims the result
- `UppercaseReader` — decorator that uppercases the result
- `LoggingReader` — decorator that prints a log line before each read

Show that any composition works: `Logging(Trim(File))`, `Uppercase(Logging(Trim(File)))`, etc.

<details><summary>Solution</summary>

```java
public interface Reader {
    String read();
}

public class FileReader implements Reader {
    private final String content;
    public FileReader(String content) { this.content = content; }
    @Override public String read() { return content; }
}

public class TrimReader implements Reader {
    private final Reader delegate;
    public TrimReader(Reader delegate) { this.delegate = delegate; }
    @Override public String read() { return delegate.read().trim(); }
}

public class UppercaseReader implements Reader {
    private final Reader delegate;
    public UppercaseReader(Reader delegate) { this.delegate = delegate; }
    @Override public String read() { return delegate.read().toUpperCase(); }
}

public class LoggingReader implements Reader {
    private final Reader delegate;
    public LoggingReader(Reader delegate) { this.delegate = delegate; }
    @Override public String read() {
        System.out.println("[log] reading...");
        String r = delegate.read();
        System.out.println("[log] read " + r.length() + " chars");
        return r;
    }
}

// usage — free composition:
Reader r = new UppercaseReader(new LoggingReader(new TrimReader(new FileReader("  hi  "))));
System.out.println(r.read());        // logs then HI
```
</details>

---

### Exercise D — Template Method + Factory

Use Template Method for a `ReportGenerator`:

- `public final String generate()` — skeleton: `fetch() → format() → addHeader() → return`
- `protected abstract List<Row> fetch()`
- `protected abstract String format(Row row)`
- `protected String header()` — default implementation subclasses may override

Then create a `CsvReport` and `HtmlReport`, and a factory that returns the right one by name.

<details><summary>Solution</summary>

```java
import java.util.List;

public abstract class ReportGenerator {
    public final String generate() {
        List<Row> rows = fetch();
        StringBuilder sb = new StringBuilder();
        sb.append(header()).append("\n");
        for (Row r : rows) sb.append(format(r)).append("\n");
        return sb.toString();
    }

    protected abstract List<Row> fetch();
    protected abstract String format(Row row);
    protected String header() { return "Report"; }
}

public class CsvReport extends ReportGenerator {
    @Override protected List<Row> fetch() { return List.of(new Row("A", 1), new Row("B", 2)); }
    @Override protected String format(Row r) { return r.name + "," + r.value; }
    @Override protected String header() { return "name,value"; }
}

public class HtmlReport extends ReportGenerator {
    @Override protected List<Row> fetch() { return List.of(new Row("A", 1), new Row("B", 2)); }
    @Override protected String format(Row r) { return "<tr><td>" + r.name + "</td><td>" + r.value + "</td></tr>"; }
    @Override protected String header() { return "<table>"; }
}

public final class Reports {
    private Reports() {}
    public static ReportGenerator forType(String type) {
        return switch (type) {
            case "csv"  -> new CsvReport();
            case "html" -> new HtmlReport();
            default -> throw new IllegalArgumentException(type);
        };
    }
}

// Row record for brevity
record Row(String name, int value) {}
```
</details>

---

### Exercise E — Observer for a stock ticker

Implement:

- `interface PriceListener { void onPrice(String symbol, double price); }`
- `StockTicker` with `subscribe`, `unsubscribe`, `update(symbol, price)` that notifies all listeners
- `ConsoleListener` (prints) and `AlertListener` (only fires if price > threshold)

Demonstrate: two listeners subscribed, both fire; unsubscribe one, the other still fires.

<details><summary>Solution</summary>

```java
import java.util.ArrayList;
import java.util.List;

public interface PriceListener {
    void onPrice(String symbol, double price);
}

public class StockTicker {
    private final List<PriceListener> listeners = new ArrayList<>();

    public void subscribe(PriceListener l)   { if (l != null) listeners.add(l); }
    public void unsubscribe(PriceListener l) { listeners.remove(l); }

    public void update(String symbol, double price) {
        for (PriceListener l : listeners) {
            try { l.onPrice(symbol, price); }
            catch (RuntimeException e) { /* isolate listener failures */ }
        }
    }
}

public class ConsoleListener implements PriceListener {
    @Override public void onPrice(String s, double p) { System.out.printf("%s = %.2f%n", s, p); }
}

public class AlertListener implements PriceListener {
    private final double threshold;
    public AlertListener(double threshold) { this.threshold = threshold; }
    @Override public void onPrice(String s, double p) {
        if (p > threshold) System.out.printf("ALERT %s crossed %.2f (now %.2f)%n", s, threshold, p);
    }
}

// usage:
StockTicker ticker = new StockTicker();
PriceListener console = new ConsoleListener();
PriceListener alert = new AlertListener(150.0);

ticker.subscribe(console);
ticker.subscribe(alert);
ticker.update("AAPL", 140);    // console only
ticker.update("AAPL", 160);    // console + alert
ticker.unsubscribe(alert);
ticker.update("AAPL", 170);    // console only
```
</details>

---

### Exercise F — Identify the pattern

For each snippet, name the pattern (Strategy / Template Method / Factory / Observer / Decorator / Adapter) and justify in one sentence.

1. `new BufferedReader(new InputStreamReader(new FileInputStream(path)))`
2. `Collections.sort(list, Comparator.comparing(User::getName))`
3. `List<String> names = List.of("a","b","c"); Collections.sort(names, ...);` — wait, that's immutable. Instead: `list.sort(Comparator.naturalOrder());`
4. A class `PaymentProcessor` with a private `PaymentMethod` field, chosen at construction from an `enum`.
5. `public interface Comparator<T> { int compare(T a, T b); }` implemented by 50 classes in the JDK.
6. `JFrame.addWindowListener(...)`, `JButton.addActionListener(...)` — Java's own event system.
7. `public abstract class HttpServlet { protected void doGet(...) {...} protected abstract void doPost(...) ... public final void service(...) { /* dispatches to doGet/doPost */ } }`

<details><summary>Answers</summary>

1. **Decorator** — `BufferedReader` and `InputStreamReader` implement the same `Reader`/`InputStream` interfaces while wrapping one another to add behavior.
2. **Strategy** — `Comparator` is the strategy interface; `Comparator.comparing(...)` builds a concrete strategy; `sort` uses whatever it's given.
3. **Strategy** — `Comparator` injected into `sort`.
4. **Strategy + Factory** — the payment method is a strategy selected from config; `PaymentProcessor` doesn't switch internally.
5. **Strategy** (or "contract + many implementations" — pattern name isn't strictly required; it's the "program to an interface" shape).
6. **Observer** — listeners register, event fires, all listeners notified.
7. **Template Method** — `service()` is the final template; subclasses override `doGet`/`doPost`; the skeleton is fixed.

The main takeaway: **patterns aren't magic — they're recognizing "interface + composition" in different costumes.**
</details>

---

### Exercise G — Wire it up with a fake (testing seam)

Given `NotificationService` that needs to send emails, refactor it to accept an injected `EmailSender` interface. Then write a **fake** `EmailSender` inside a test-like `main` that records messages, and verify (a) the service calls it correctly, (b) nothing leaves the machine.

<details><summary>Solution</summary>

```java
public interface EmailSender {
    void send(String to, String subject, String body);
}

public class NotificationService {
    private final EmailSender sender;
    public NotificationService(EmailSender sender) { this.sender = sender; }

    public void sendWelcome(String email, String name) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("email");
        sender.send(email, "Welcome", "Hi " + name + ", welcome aboard.");
    }
}

// fake:
class RecordingEmailSender implements EmailSender {
    final java.util.List<String> sent = new java.util.ArrayList<>();
    @Override public void send(String to, String subj, String body) {
        sent.add(to + " | " + subj + " | " + body);
    }
}

// main as pseudo-test:
public class Demo {
    public static void main(String[] args) {
        RecordingEmailSender fake = new RecordingEmailSender();
        NotificationService svc = new NotificationService(fake);
        svc.sendWelcome("a@b.com", "Alice");

        if (fake.sent.size() != 1) throw new AssertionError("expected 1 email");
        if (!fake.sent.get(0).contains("a@b.com")) throw new AssertionError("wrong recipient");
        System.out.println("✅ verified: " + fake.sent.get(0));
    }
}
```

**The seam:** `NotificationService` depends on `EmailSender` (interface). Production wires `new GmailEmailSender()`; tests wire `RecordingEmailSender`. **No change** to `NotificationService` in either case.
</details>

---

## 8. Self-check

Answer without looking:

1. Why is `Stack extends ArrayList` a design error? Name the two things a caller can do to break the stack's invariants.
2. When is inheritance the right tool, and when is composition the right tool? Give one scenario each.
3. What does **delegation** mean, and how does it relate to composition?
4. **Strategy** vs **Template Method** — what's the structural difference? When would you pick each?
5. What problem does **Factory** solve that a direct `new` doesn't?
6. How does **Observer** relate to polymorphism?
7. Why is **Decorator** better than making one subclass per feature combination?
8. What's the difference between **Decorator** and **Adapter**? (Both wrap, but — ?)
9. What is a **seam** in code, and why are interfaces the primary seam in Java?
10. What is **dependency injection**, and why does it need interfaces to be useful?
11. Name three of the **patterns** above and, for each, name the **pillars** it uses.
12. Why is overusing patterns an **anti-pattern**? What's the cost of unnecessary indirection?
13. In the shipping refactor, three patterns appeared together. Name them and say what each contributed.
14. If `OrderService` takes 12 constructor args, what does that usually indicate, and what's the typical fix?

---

## What's next

You now have the **design-level** tools that make the pillars combine:

- **Stage 1:** classes and objects
- **Stage 2:** encapsulation and invariants
- **Stage 3:** inheritance and composition
- **Stage 4:** polymorphism and dynamic dispatch
- **Stage 5:** abstraction via interfaces and abstract classes
- **Stage 6:** patterns that combine the pillars — Strategy, Template Method, Factory, Observer, Decorator, Adapter — plus DI and refactoring as the profession's daily use of them

The remaining stages get into **language features that refine the pillars**:

- **Stage 7** covers what most "Java OOP" courses skip: **`equals`/`hashCode`/`toString`** done correctly, **generics** (why `List<Dog>` isn't `List<Animal>`, bounded types, wildcards), **records** (immutable data), **enums** as real objects, **exceptions** as OOP citizens (hierarchies, `finally`, try-with-resources), **inner and anonymous classes**, and **functional interfaces + lambdas** (which are just "anonymous strategies").

If you continue, say **"Stage 7"** — it's the most **Java-specific** stage, and it's where the OOP you've learned gets applied to the parts of Java that trip up even intermediate developers: the `equals`/`hashCode` contract, variance in generics, and exceptions in the hierarchy.



<!-- SOURCE: s7.md -->
# File: s7.md

# File: /pragraming/javaCore/oop java/s7.md

# Stage 7 — The Java-Specific Refinements

Everything before this stage was **the OOP core**: classes, encapsulation, inheritance, polymorphism, abstraction, composition, patterns. Stage 7 is **Java-specific** — the language features and contracts that professionals use every day, and that most "OOP in Java" courses either skip or teach badly.

Seven topics, each a small self-contained refinement of what you already know:

1. **The `Object` contract** — `equals`, `hashCode`, `toString` — the three methods every class inherits and almost every class should override, **correctly**.
2. **Generics** — variance, bounds, wildcards, erasure — why `List<Dog>` isn't `List<Animal>`, and how to write flexible APIs.
3. **Records** — immutable data classes with automatic correctness.
4. **Enums as objects** — they have fields, methods, constructors, and can implement interfaces.
5. **Exceptions as OOP citizens** — hierarchies, checked vs unchecked, try-with-resources.
6. **Nested and anonymous classes** — when inner, static nested, local, and anonymous are each right.
7. **Lambdas and functional interfaces** — anonymous strategies, the fourth pillar's modern syntax.

Each topic is worth a full lesson. This stage ties them together because in real Java, **all seven appear in every non-trivial class**.

---

## 1. The `Object` contract — `equals`, `hashCode`, `toString`

Every Java class inherits three methods from `java.lang.Object` that behave "correctly" by default only for identity-based semantics — which is almost never what you want for a **value** class.

### 1.1 `toString` — the easy one

Default: `ClassName@hashcode` (e.g. `com.myapp.User@1b6d3586`). Override on any class whose instances you'll print, log, or debug.

```java
public class User {
    private final String name;
    private final int age;

    public User(String name, int age) { this.name = name; this.age = age; }

    @Override
    public String toString() {
        return "User{name='" + name + "', age=" + age + "}";
    }
}
```

`System.out.println(user)`, `"" + user`, and `String.format("%s", user)` all call `toString()`. **Never** return `null` — it will print `"null"` but silently break log formatting.

### 1.2 `equals` — the harder one

Default `Object.equals` is **reference equality** — `a == b`:

```java
User a = new User("Alice", 30);
User b = new User("Alice", 30);
a.equals(b);        // false — different objects, same data
a == b;             // false
```

For value classes (Money, User, Point, Date, Order), you want **value equality**: two objects are equal if their state is equal. Override `equals`:

### The contract (memorize this)

`equals` must be:

| Property | Statement |
|----------|-----------|
| **Reflexive** | `x.equals(x)` is always `true` |
| **Symmetric** | `x.equals(y)` iff `y.equals(x)` |
| **Transitive** | If `x.equals(y)` and `y.equals(z)`, then `x.equals(z)` |
| **Consistent** | Repeated calls return the same answer (assuming no mutation) |
| **Non-null** | `x.equals(null)` is `false`, never throws |

Breaking **any** of these breaks `HashMap`, `HashSet`, `List.contains`, and every collection. Get it right once and never worry again.

### The standard `equals` template

```java
public class User {
    private final String name;
    private final int age;

    public User(String name, int age) { this.name = name; this.age = age; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                     // reflexive fast path
        if (o == null || getClass() != o.getClass())    // type + null check
            return false;
        User user = (User) o;
        return age == user.age
            && Objects.equals(name, user.name);         // null-safe field comparison
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age);                  // must agree with equals
    }

    @Override
    public String toString() {
        return "User{name='" + name + "', age=" + age + "}";
    }
}
```

### Rules of the template

1. **Parameter must be `Object`** — not `User`. `equals(User)` is an **overload**, not an override. The compiler won't warn you without `@Override`, which is why you **always** add `@Override`.
2. **`this == o`** — fast path for identity, and required for reflexive.
3. **`o == null || getClass() != o.getClass()`** — null check, and precise type check. (See §1.5 for `getClass()` vs `instanceof`.)
4. **Cast** after the check.
5. **Field comparison via `Objects.equals(a, b)`** — null-safe. `a.equals(b)` NPEs if `a` is null.
6. **Primitives compared with `==`** — `age == user.age`.
7. **Arrays compared with `Arrays.equals`** (and `Arrays.hashCode`).
8. **Every field used in `equals` must be in `hashCode`** — see §1.3.

### 1.3 `hashCode` — the other half

`hashCode` must satisfy:

> **If `a.equals(b)` is `true`, then `a.hashCode() == b.hashCode()`.**

The converse is **not** required: two unequal objects **may** have the same hash (collision). But they must be consistent when equal.

**Why it matters:** `HashMap` and `HashSet` use `hashCode` to pick a bucket, then `equals` to disambiguate within the bucket. If two equal objects have **different** hashCodes, they'll land in different buckets and the map won't find them.

```java
Map<User, String> map = new HashMap<>();
map.put(new User("Alice", 30), "admin");

map.get(new User("Alice", 30));    // ✅ "admin" — thanks to equals + hashCode
// If hashCode weren't overridden, this would return null (different hash buckets)
```

**Standard implementation:**

```java
@Override
public int hashCode() {
    return Objects.hash(name, age);
}
```

`Objects.hash(...)` handles nulls and combines fields correctly. For hot paths, a hand-rolled 31-multiplier hash is faster but only marginally.

**Golden rule:** override `hashCode` **if and only if** you override `equals`. Override both together, or neither.

### 1.4 Mutable fields break `hashCode` — a trap

```java
User u = new User("Alice", 30);
Set<User> set = new HashSet<>();
set.add(u);
u.setAge(31);                 // if age is mutable and used in hashCode
set.contains(u);              // ❌ false — u's hash bucket changed
```

**Consequence:** if a field is used in `equals`/`hashCode`, make it **`final`** or treat the object as **immutable** once it's in a collection. This is why **records** (§3) are so valuable — they make this issue impossible.

### 1.5 `getClass()` vs `instanceof` in `equals`

The two variants:

| Check | Behavior | Breaks symmetry when |
|-------|----------|----------------------|
| `getClass() != o.getClass()` | Requires exact same class | Subclass is "unequal" to parent — but this is symmetric |
| `!(o instanceof User)` | Allows subclass to equal parent | `Parent.equals(Child)` might return true, `Child.equals(Parent)` returns false |

`instanceof` breaks **symmetry** when the subclass adds fields. Concrete breakage:

```java
class User {
    String name;
    public boolean equals(Object o) {
        return o instanceof User && ((User) o).name.equals(name);    // instanceof
    }
}
class AdminUser extends User {
    String role;
    @Override public boolean equals(Object o) {
        return o instanceof AdminUser
            && ((AdminUser) o).role.equals(role)
            && super.equals(o);
    }
}

User u = new User(); u.name = "a";
AdminUser a = new AdminUser(); a.name = "a"; a.role = "admin";

u.equals(a);        // true — u sees AdminUser as a User
a.equals(u);        // false — a requires AdminUser + role match
// Symmetry broken. Worse: this breaks the Set contract.
```

**The advice:**

- **`getClass()` for simple cases** — no subclassing surprises.
- **`instanceof` only if you're deliberately designing for inheritance**, and then use the **`canEqual` pattern** below.
- **Best of all: avoid the problem.** `final` classes, records, or composition instead of subclassing value types.

### The `canEqual` pattern (for inheritance + equals)

```java
class User {
    protected boolean canEqual(Object other) { return other instanceof User; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        if (!other.canEqual(this)) return false;
        return Objects.equals(name, other.name);
    }
}

class AdminUser extends User {
    @Override protected boolean canEqual(Object other) { return other instanceof AdminUser; }

    @Override public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        AdminUser other = (AdminUser) o;
        return Objects.equals(role, other.role);
    }
}
```

`canEqual` breaks symmetry-preserving equality chains — but it's ugly. **Prefer records or composition** and you'll never need this.

### 1.6 Equality checklist

- [ ] Overriding `equals`? Also override `hashCode`.
- [ ] Parameter is `Object`, not the concrete type.
- [ ] `@Override` on both.
- [ ] `this == o` fast path.
- [ ] `null` check + class check (or `instanceof` with `canEqual`).
- [ ] `Objects.equals` for reference fields; `==` for primitives; `Arrays.equals` for arrays.
- [ ] `hashCode` uses **all** fields from `equals`.
- [ ] Fields used in `equals`/`hashCode` are **immutable**.
- [ ] Subclassing? Reconsider — records or composition avoid the problem.

---

## 2. Generics — variance, bounds, wildcards, erasure

Generics were introduced in Java 5 to make collections **type-safe**. They replace the "everything is `Object` and cast at the end" pattern. They're also the feature that confuses beginners the most, because Java's generics are **invariant** and **erased** — two properties you must internalize.

### 2.1 The problem — pre-generics collections

Before Java 5:

```java
List names = new ArrayList();       // List<Object>
names.add("Alice");
names.add(42);                      // ✅ compiles — mixed types allowed
String first = (String) names.get(1);   // 💥 ClassCastException at runtime
```

You find the bug at **runtime**, far from where it was introduced. Generics move it to **compile time**:

```java
List<String> names = new ArrayList<>();
names.add("Alice");
names.add(42);                          // ❌ compile error
String first = names.get(1);            // ✅ no cast needed
```

### 2.2 Generic classes and methods

```java
public class Box<T> {
    private T content;

    public void put(T item) { this.content = item; }
    public T get()          { return content; }
}

Box<String> sb = new Box<>();
sb.put("hello");
String s = sb.get();                    // no cast

Box<Integer> ib = new Box<>();
ib.put(42);
int n = ib.get();
```

`T` is a **type parameter** — a placeholder filled at use. You can have multiple:

```java
public class Pair<A, B> {
    private final A first;
    private final B second;
    public Pair(A a, B b) { first = a; second = b; }
    public A first()  { return first; }
    public B second() { return second; }
}
```

Generic **methods** — the type parameter is declared before the return type:

```java
public static <T> T identity(T value) { return value; }    // T on the return type + params

public static <T extends Comparable<T>> T max(T a, T b) {  // bounded
    return a.compareTo(b) >= 0 ? a : b;
}
```

### 2.3 Invariance — the property that surprises everyone

```java
List<Dog> dogs = new ArrayList<>();
List<Animal> animals = dogs;              // ❌ compile error
```

**Why?** Consider what would happen if it compiled:

```java
List<Animal> animals = dogs;              // hypothetical
animals.add(new Cat());                   // legal for List<Animal> — adds a Cat
Dog d = dogs.get(0);                      // 💥 reads a Cat, casts to Dog at runtime
```

Java prevents this by making generics **invariant**: `List<Dog>` is **not** a subtype of `List<Animal>`. Even though `Dog extends Animal`, `List<Dog>` doesn't "extend" `List<Animal>` in the type system.

### 2.4 Arrays are the exception — and they're unsound

**Arrays are covariant**:

```java
Dog[] dogs = new Dog[3];
Animal[] animals = dogs;                  // ✅ compiles
animals[0] = new Cat();                   // 💥 ArrayStoreException at RUNTIME
```

Java's array covariance is famously "unsound" — the compiler lets it through, the JVM catches it at runtime. Generics fixed this design mistake by making `List` **invariant** (compile-time error), which is strictly better.

**Practical takeaway:** prefer `List<T>` over `T[]` in APIs. Arrays and generics don't mix well.

### 2.5 Wildcards — the escape hatch

If you genuinely need **`List<Dog>`** to be usable where **`List<? extends Animal>`** is expected, use a wildcard.

```java
// Upper-bounded: accepts List<Dog>, List<Cat>, List<Animal>, List<Object>
static void printAnimals(List<? extends Animal> list) {
    for (Animal a : list) a.speak();      // ✅ reads work — element IS-A Animal
    // list.add(new Cat());               // ❌ cannot add — type is unknown
}

// Lower-bounded: accepts List<Animal>, List<Object>, but NOT List<Dog>
static void addDog(List<? super Dog> list) {
    list.add(new Dog("Rex"));             // ✅ write works — List accepts any Dog
    // Dog d = list.get(0);               // ❌ cannot read as Dog — element could be Object
}

// Unbounded: accepts List<Anything>
static int count(List<?> list) {
    return list.size();                   // ✅ can only use Object methods / size()
}
```

### PECS — the mnemonic

> **P**roducer **E**xtends, **C**onsumer **S**uper.

- If your code **reads** from the collection (produces values from it) → use `? extends T`.
- If your code **writes** to it (consumes values into it) → use `? super T`.
- If it does both → don't use a wildcard; ask for `List<T>` exactly.

| Wildcard | Meaning | Read as | Write? |
|----------|---------|---------|--------|
| `List<? extends Animal>` | "any list whose element is an Animal or subtype" | `Animal` (safely) | ❌ no |
| `List<? super Dog>` | "any list that can accept a Dog" | only `Object` | ✅ `add(Dog)` |
| `List<?>` | "any list" | only `Object` | ❌ no |

**Real-world example** — `Collections.copy`:

```java
public static <T> void copy(List<? super T> dest, List<? extends T> src) {
    for (int i = 0; i < src.size(); i++) dest.set(i, src.get(i));
}
```

`src` is a producer (`? extends T`), `dest` is a consumer (`? super T`). Elegant, and only possible because of PECS.

### 2.6 Bounded types

```java
// Single bound
public <T extends Comparable<T>> T max(Collection<T> items) { ... }

// Multiple bounds: class first, then interfaces
public <T extends Number & Comparable<T>> double sum(List<T> list) {
    double s = 0;
    for (T t : list) s += t.doubleValue();
    return s;
}
```

Inside a method with `<T extends Comparable<T>>`, you can call `compareTo`. Outside, the caller must supply a `T` that satisfies the bound.

### 2.7 Type erasure — the fundamental limitation

**Generics are a compile-time-only feature.** At runtime, `List<String>` and `List<Integer>` are **the same `List`**. The type argument is erased.

Consequences:

```java
List<String>  a = new ArrayList<>();
List<Integer> b = new ArrayList<>();
a.getClass() == b.getClass();                // ✅ true — both are java.util.ArrayList

// You cannot:
// ❌ new T()                               — no constructor for T
// ❌ new T[10]                             — arrays of generics forbidden
// ❌ T.class, T.class.cast(x)
// ❌ if (x instanceof T)                   — erased
// ❌ if (x instanceof List<String>)        — erased
// ✅ if (x instanceof List<?>)             — OK
```

**What erasure means for your API:**

- **Overloading by type parameter fails** — you can't have `void f(List<String>)` and `void f(List<Integer>)` in the same class (same erasure).
- **Runtime checks are on raw type only** — you can only test `instanceof List` or `instanceof List<?>`.
- **The compiler inserts casts** — the cast from `T` to the concrete type happens where you use it, and `ClassCastException` can come from a line that doesn't look like it has a cast. This is why **unchecked warnings** matter.

**Why erasure?** Backward compatibility — pre-Java-5 code (raw types) had to keep working. The design trade-off was erasure over runtime reification.

### 2.8 Raw types — the thing to avoid

```java
List raw = new ArrayList();       // raw — no type argument
raw.add("hi");                    // ✅ compiles (unchecked warning)
raw.add(42);                      // ✅ compiles (unchecked warning)
String s = (String) raw.get(1);   // 💥 ClassCastException at runtime
```

Raw types exist only for backward compatibility. **Never** use them in new code. If you see an "unchecked" warning, fix the type — don't add `@SuppressWarnings` without understanding why.

### 2.9 Generics + inheritance cheat sheet

| Expression | Compiles? | Why |
|-----------|:---------:|-----|
| `List<Dog>` → `List<Animal>` | ❌ | invariance |
| `List<Dog>` → `List<? extends Animal>` | ✅ | upper wildcard |
| `List<Animal>` → `List<? super Dog>` | ✅ | lower wildcard |
| `List<Dog>` → `List<?>` | ✅ | unbounded wildcard |
| `ArrayList<Dog>` → `List<Dog>` | ✅ | `ArrayList` implements `List` |
| `Dog[]` → `Animal[]` | ✅ | array covariance (unsound, runtime-checked) |
| `List<Animal>` → `List<Dog>` | ❌ | downcast not allowed implicitly |
| `List<Dog>` → `List<Object>` | ❌ | invariance |

---

## 3. Records — immutable data classes, done right

Records (final since Java 16) are **automatic immutable value classes**. A one-line record replaces 40 lines of getters, constructor, `equals`, `hashCode`, and `toString` — all **correct**, and immune to the equality pitfalls in §1.

### 3.1 The basics

```java
public record Point(int x, int y) { }
```

That's the whole class. The compiler generates:

- `private final int x;` and `private final int y;`
- A canonical constructor `Point(int x, int y)`
- Accessors: **`x()`** and **`y()`** — not `getX()`/`getY()`
- `equals` — **value equality** over `x` and `y`
- `hashCode` — based on `x` and `y`
- `toString` — `"Point[x=1, y=2]"`

```java
Point p1 = new Point(1, 2);
Point p2 = new Point(1, 2);
p1.equals(p2);              // ✅ true
p1.hashCode() == p2.hashCode();   // ✅ true
p1.x();                     // 1
System.out.println(p1);     // Point[x=1, y=2]
```

### 3.2 Compact constructor — validation

Add validation without rewriting the field assignments:

```java
public record Range(int min, int max) {
    public Range {                                  // compact form
        if (min > max) throw new IllegalArgumentException("min > max");
    }
}
```

The body runs **before** the fields are assigned. The compiler still inserts `this.min = min; this.max = max;` at the end. This is the intended place for invariant checks.

**Or the explicit form** (if you need to transform arguments):

```java
public record Username(String value) {
    public Username(String value) {
        this.value = Objects.requireNonNull(value).trim().toLowerCase();
    }
}
```

### 3.3 What records can have

- **Additional methods**: yes.
- **Static fields**: yes.
- **Static methods**: yes.
- **Additional constructors**: yes (must delegate to the canonical one).
- **`implements` interfaces**: yes.
- **`extends` classes**: ❌ — they implicitly extend `Record`.

```java
public record Person(String name, int age) implements Comparable<Person> {
    public Person {                                 // compact constructor with validation
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        if (age < 0) throw new IllegalArgumentException("age");
    }

    public String greeting() { return "Hi, I'm " + name; }

    @Override
    public int compareTo(Person o) {
        return Integer.compare(this.age, o.age);
    }
}
```

### 3.4 What records cannot do

- **Mutable fields** — records are immutable by design. No setters.
- **Extend another class** — they already extend `Record`.
- **Be extended** — records are implicitly `final`.
- **Declare instance fields** beyond the record components.

### 3.5 When to use records — and when not

**Use records for:**

- **Value types** — Money, Point, Date, Range, Coordinates, RGB color.
- **DTOs** — data transfer objects (JSON payloads, API responses).
- **Multi-return values** — instead of `Pair` or output parameters: `record MinMax(int min, int max)`.
- **Intermediate tuples** in streams and pattern matching.

**Do NOT use records for:**

- **Entities with identity** — a `User` with a mutable database `id` is not a value type.
- **Objects with mutable state** — records can't be mutated.
- **Objects with lazy initialization** — records assume eager construction.
- **Frameworks that require no-arg constructors** — JPA entities, some serialization libraries (Jackson needs extra setup for records).

### 3.6 Records vs classic classes

| Aspect | Record | Classic class |
|--------|--------|---------------|
| Immutability | Built-in | Manual `final` fields |
| `equals`/`hashCode`/`toString` | Auto | Manual (or Lombok) |
| Accessors | `x()` | `getX()` |
| Boilerplate | Minimal | Heavy |
| Inheritance | None (extend `Record`) | Full |
| Mutable state | No | Yes |
| Custom validation | Compact constructor | Constructor |

**Rule:** if your class is "data with no identity," reach for a `record` first. If you need mutable state or inheritance, use a class.

---

## 4. Enums — objects with a fixed set of instances

Most languages give you enums as "named integers." Java's enums are **full classes** with fields, methods, constructors, and interfaces — and each constant is an **instance** of the enum type.

### 4.1 The basics

```java
public enum Color { RED, GREEN, BLUE }
```

Compiler generates:

- `Color` is a class extending `Enum<Color>`
- Three `public static final Color` instances: `RED`, `GREEN`, `BLUE`
- `values()` — returns `Color[]` of all constants
- `valueOf(String)` — returns the named constant
- `name()` and `ordinal()` on each constant

```java
Color c = Color.RED;
c.name();                    // "RED"
c.ordinal();                 // 0

Color[] all = Color.values();  // [RED, GREEN, BLUE]
Color x = Color.valueOf("GREEN");

switch (c) {
    case RED   -> System.out.println("warm");
    case GREEN -> System.out.println("go");
    case BLUE  -> System.out.println("cool");
}
```

### 4.2 Enums with state and methods

```java
public enum Planet {
    MERCURY(3.303e+23, 2.4397e6),
    VENUS  (4.869e+24, 6.0518e6),
    EARTH  (5.976e+24, 6.37814e6);

    private final double mass;      // kg
    private final double radius;    // m

    Planet(double mass, double radius) {   // implicit private
        this.mass = mass;
        this.radius = radius;
    }

    public double surfaceGravity() {
        double G = 6.67300E-11;
        return G * mass / (radius * radius);
    }
}

Planet.EARTH.surfaceGravity();     // ~9.81
```

### 4.3 Enums with interface implementation

```java
public interface Operation {
    int apply(int a, int b);
}

public enum ArithmeticOp implements Operation {
    ADD      { @Override public int apply(int a, int b) { return a + b; } },
    SUBTRACT { @Override public int apply(int a, int b) { return a - b; } },
    MULTIPLY { @Override public int apply(int a, int b) { return a * b; } };

    public static ArithmeticOp parse(String symbol) {
        return switch (symbol) {
            case "+" -> ADD;
            case "-" -> SUBTRACT;
            case "*" -> MULTIPLY;
            default  -> throw new IllegalArgumentException(symbol);
        };
    }
}

ArithmeticOp.ADD.apply(2, 3);   // 5
```

Each constant has its **own class body** — an anonymous subclass of `ArithmeticOp` that provides a different `apply`. This is a compact and powerful form of the Strategy pattern.

### 4.4 `EnumSet` and `EnumMap`

For enums specifically, the JDK provides faster, more compact collections:

```java
EnumSet<Color> warm = EnumSet.of(Color.RED, Color.GREEN);
EnumSet<Color> all  = EnumSet.allOf(Color.class);

EnumMap<Color, String> names = new EnumMap<>(Color.class);
names.put(Color.RED, "Stop");
```

`EnumSet` is internally a bit-vector — faster than `HashSet` and more compact. `EnumMap` uses an array indexed by `ordinal()`. **Always prefer these** over `HashSet<Color>`/`HashMap<Color, V>`.

### 4.5 Enum rules — memorize

- **Constructors are implicitly `private`** — cannot be `public` or `protected`.
- **Enums are implicitly `final`** — cannot be extended (except by anonymous bodies per constant).
- **`values()`** returns a fresh array each call — **don't** store it in a mutable field.
- **`ordinal()` changes if you reorder constants** — never serialize ordinals or use them as persistent IDs.
- **`name()` is stable** — use it for persistence, but `valueOf` matches exactly.
- **`switch` on enum is exhaustive-friendly** (especially with `sealed` or if you have `-Xlint`).

### 4.6 When to use enums

**Use an enum whenever:**

- The set of values is **fixed at compile time** — days of week, status codes, plan tiers, states of a state machine, operation types.
- You need to **switch on it**.
- You want to **guarantee validity** — a `Color` can only be one of three things; a `String` can be anything.

**Don't use an enum for:**

- Values that **change at runtime** — user-defined tags, categories from a database.
- Values that **grow with the codebase** — plugin types from other JARs.

**Enums are the strongest form of a closed hierarchy.** With `sealed` (Stage 5), you can combine the two: `sealed interface Shape permits Circle, Square, Triangle` — an enum for the cases, or a sealed hierarchy for classes that need data.

---

## 5. Exceptions — OOP citizens, not error codes

Exceptions in Java aren't just error signaling — they're **objects in a hierarchy**. That hierarchy is part of the design, and how you structure your own exceptions is an OOP decision.

### 5.1 The hierarchy

```
Throwable
├── Error                    (JVM-level, don't catch)
│   ├── OutOfMemoryError
│   ├── StackOverflowError
│   └── AssertionError
└── Exception
    ├── RuntimeException     (unchecked — "programming errors")
    │   ├── NullPointerException
    │   ├── IllegalArgumentException
    │   ├── IllegalStateException
    │   ├── IndexOutOfBoundsException
    │   └── ClassCastException
    └── (everything else)    (checked — "recoverable conditions")
        ├── IOException
        ├── SQLException
        ├── InterruptedException
        └── ReflectiveOperationException
```

**The two worlds:**

| | Checked | Unchecked |
|--|---------|-----------|
| Parent | `Exception` (not `RuntimeException`) | `RuntimeException` or `Error` |
| Compiler forces handling? | **Yes** — must catch or declare `throws` | No |
| Represents | Recoverable conditions (I/O, network, DB) | Programming errors (null, illegal argument, wrong state) |
| Typical caller action | Handle, retry, wrap, propagate | Fix the code — don't catch |
| Examples | `IOException`, `SQLException` | `NullPointerException`, `IllegalArgumentException` |

### 5.2 The `try`/`catch`/`finally` contract

```java
try {
    // risky operation
} catch (FileNotFoundException e) {
    // handle specific case
} catch (IOException e) {
    // handle broader case
} finally {
    // always runs — cleanup
}
```

**Rules:**

- `catch` clauses are checked **in order** — most specific first. A broader catch earlier makes later ones unreachable (compile error).
- `finally` runs whether `try` succeeded, threw, or `return`ed. If `finally` also `return`s or throws, it **overrides** the `try`'s result — don't do that.
- **Multi-catch** (Java 7+): `catch (IOException | SQLException e)` — when handling is identical.

### 5.3 Try-with-resources — the modern cleanup

The `finally` block is error-prone; **try-with-resources** is the fix for anything that holds a resource.

```java
try (BufferedReader br = new BufferedReader(new FileReader(path))) {
    return br.readLine();
}
// br.close() is called automatically — even if readLine() throws
```

**Requirements:** the resource must implement `AutoCloseable` (or `Closeable`). Multiple resources allowed:

```java
try (Connection conn = ds.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
    while (rs.next()) { ... }
}
```

Closed in **reverse order**, each with its own `close()` guarded by try/catch (if one throws, the rest still run; suppressed exceptions are attached). This is the **only correct** way to clean up resources in modern Java.

### 5.4 Throwing and declaring

```java
// Unchecked — just throw; no `throws` clause needed
public void setAge(int age) {
    if (age < 0) throw new IllegalArgumentException("age must be >= 0: " + age);
    this.age = age;
}

// Checked — must be declared
public String readFile(Path p) throws IOException {
    return Files.readString(p);
}
```

**Consumers must handle checked exceptions:**

```java
try {
    String content = readFile(Path.of("data.txt"));
} catch (IOException e) {
    log.error("Failed to read", e);
}
```

Or **declare** and propagate:

```java
public void load(Path p) throws IOException {
    String s = readFile(p);
    // ...
}
```

### 5.5 Custom exceptions — the OOP part

**Custom exceptions extend the closest matching base.** This is the OOP decision in exception design.

```java
// Unchecked — a programming error / contract violation
public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) { super(message); }
}

// Checked — caller must handle (e.g. a business flow that should be recoverable)
public class PaymentFailedException extends Exception {
    public PaymentFailedException(String message, Throwable cause) { super(message, cause); }
}
```

**Rules:**

- **Extend the most specific matching base.** If a null check fails, `IllegalArgumentException`. If a state machine is violated, `IllegalStateException`. If a domain-specific business error, extend `RuntimeException` with a domain name.
- **Name it after the condition** — `InsufficientFundsException`, not `BankException`.
- **Provide a `(String message)` constructor and, if wrapping, `(String message, Throwable cause)`** — always.
- **Don't invent a checked exception for a programming error** — that forces every caller to `catch`/`throws` for a bug they should just fix.
- **Don't extend `Error`** — that's reserved for JVM-level failures.

### 5.6 Exception chaining — preserve the cause

When you catch and rethrow a different exception, **always include the original as the cause**:

```java
try {
    return loadUser(id);
} catch (SQLException e) {
    throw new UserNotFoundException("User " + id + " not found", e);
    //                                                     ^ cause preserved
}
```

Without the cause, `getCause()` returns null and you lose the stack trace of the real error. Stack traces become "where it was wrapped" instead of "where it broke."

### 5.7 Exceptions — anti-patterns

- **Catching and doing nothing** — `catch (Exception e) {}`. The error disappears. At minimum, log it.
- **Catching `Exception` or `Throwable`** — swallows `NullPointerException`, `OutOfMemoryError`, and every other problem. Catch the **narrowest** type that can occur.
- **Using exceptions for control flow** — `try { ... } catch (Foo e) { ... }` for a normal condition. Exceptions are expensive and semantically reserved for exceptional cases.
- **`return` in `finally`** — masks exceptions. Don't.
- **Throwing a raw `RuntimeException`** — always prefer a specific subtype (`IllegalArgumentException`, `IllegalStateException`) or a custom exception.
- **Not cleaning up** — use try-with-resources, not manual `finally`.
- **Defining checked exceptions for application logic** — they pollute every caller's signature. Prefer unchecked for programming errors, checked only when the caller can genuinely recover.

---

## 6. Nested and anonymous classes

A class can be declared **inside** another class. Four kinds, each with distinct semantics:

| Kind | Declaration | Has outer `this`? | Lifetime |
|------|-------------|:-----------------:|----------|
| **Static nested** | `static class Inner` | ❌ | Independent |
| **Inner (non-static)** | `class Inner` | ✅ | Tied to an outer instance |
| **Local** | Inside a method | ✅ | Scoped to the method |
| **Anonymous** | `new Interface() { ... }` | ✅ | One-off instance |

### 6.1 Static nested class

```java
public class Outer {
    private static int count = 0;

    public static class Builder {
        public void build() { count++; }       // can touch static members of Outer
    }
}

Outer.Builder b = new Outer.Builder();
```

No outer instance required. Use this when the nested class is a **helper** that doesn't need to see an outer instance. `Map.Entry`, `StringBuilder` (not nested but analogous), and every `Builder` are static nested classes.

### 6.2 Inner (non-static) class

```java
public class Outer {
    private int value = 42;

    public class Inner {
        public int readOuter() { return value; }     // implicitly Outer.this.value
        public Outer outer()   { return Outer.this; }
    }
}

Outer o = new Outer();
Outer.Inner i = o.new Inner();
i.readOuter();                                    // 42
```

Each `Inner` instance is tied to one `Outer` instance. Use when the inner object **belongs to** an outer object. **Costs:** every inner instance holds a reference to its outer (memory leak if outer is large), and iteration ordering with streams is trickier.

**Rule:** if the inner class doesn't use any outer instance field, make it **static**. This is the most common refactor.

### 6.3 Local class

```java
public void process(int threshold) {
    class Validator {
        boolean isValid(int x) { return x > threshold; }    // captures local
    }
    Validator v = new Validator();
    // ...
}
```

Declared inside a method, scoped to it. Rare in practice — anonymous classes and lambdas cover most needs.

### 6.4 Anonymous class — one-off instances

```java
Comparator<String> byLength = new Comparator<String>() {
    @Override public int compare(String a, String b) {
        return Integer.compare(a.length(), b.length());
    }
};
```

Creates an instance of an **anonymous subclass** of `Comparator`. Useful when you need a one-shot instance, especially pre-Java 8. **Modern Java:** for functional interfaces, use a **lambda** — shorter and equally expressive (§7).

```java
Comparator<String> byLength = (a, b) -> Integer.compare(a.length(), b.length());
```

**When anonymous classes are still right:**

- Implementing **multiple methods** (lambda requires exactly one abstract method).
- **Extending a class** (not just implementing an interface) with a one-off subclass.
- Overriding **stateful behavior** — lambdas can't have instance fields.

### 6.5 Access rules — what nested classes can see

A nested class can access **all** members of the outer class, including `private` ones (compiler-generated synthetic accessors). This is the reason `Builder` and `Inner` patterns work smoothly.

```java
public class Outer {
    private int secret = 42;

    static class Nested {
        // Cannot read `secret` — no outer instance
    }

    class Inner {
        int peek() { return secret; }     // ✅ inner has outer reference
    }
}
```

### 6.6 When to use each

| Use | Reason |
|-----|--------|
| **Static nested** | Helper class scoped to the outer — `Builder`, `Entry`, `Node` in a tree |
| **Inner** | Object genuinely tied to an outer instance — `Iterator` of a collection |
| **Local** | Temporary helper needed only in one method — rare |
| **Anonymous** | One-shot multi-method implementation, or subclassing a class |
| **Lambda** | One-shot **single-method** implementation (functional interface) |

---

## 7. Lambdas and functional interfaces — anonymous strategies, modern

A **lambda** is shorthand for "an anonymous implementation of a functional interface." A **functional interface** is an interface with **exactly one abstract method** — SAM.

Stage 5 already introduced functional interfaces as a concept. Here's the mechanics.

### 7.1 The functional interface

```java
@FunctionalInterface
public interface Transformer {
    String transform(String input);
    // Can also have default, static, private methods — those don't count
}
```

The `@FunctionalInterface` annotation is optional but useful: the compiler errors if someone later adds a second abstract method.

### 7.2 Lambda syntax

Three forms:

```java
Transformer upper = s -> s.toUpperCase();              // single arg, expression body
Transformer addBang = s -> { return s + "!"; };        // block body, explicit return
Transformer nullSafe = (String s) -> s == null ? "" : s;   // explicit type

// Zero args:
Runnable r = () -> System.out.println("run");

// Multiple args:
Comparator<String> c = (a, b) -> a.compareTo(b);
```

The lambda's parameter types are inferred from the **target type** — the interface the lambda is assigned to. A lambda has no type of its own; it has to be assigned to a functional interface.

### 7.3 Method references — even shorter

A **method reference** is `ClassName::methodName` — shorthand for a lambda that just calls one method.

Four kinds:

| Kind | Example | Equivalent lambda |
|------|---------|-------------------|
| **Static method** | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| **Instance method on a particular object** | `System.out::println` | `s -> System.out.println(s)` |
| **Instance method on the receiver** | `String::toUpperCase` | `s -> s.toUpperCase()` |
| **Constructor** | `ArrayList::new` | `() -> new ArrayList<>()` |

```java
List<String> names = List.of("Charlie", "Alice", "Bob");
names.forEach(System.out::println);                     // instance method on a bound object
names.stream().map(String::toUpperCase).forEach(System.out::println);
names.sort(String::compareToIgnoreCase);
```

**Rule:** if the lambda body **just calls a method** with no extra logic, use a method reference. It's shorter and clearer.

### 7.4 The `java.util.function` catalog

These cover 90% of real usage:

| Interface | Method | Use |
|-----------|--------|-----|
| `Supplier<T>` | `T get()` | Provide a value later |
| `Consumer<T>` | `void accept(T t)` | Do something with a value |
| `Function<T,R>` | `R apply(T t)` | Transform |
| `Predicate<T>` | `boolean test(T t)` | Filter |
| `BiFunction<T,U,R>` | `R apply(T t, U u)` | Two-arg transform |
| `UnaryOperator<T>` | `T apply(T t)` | Same-type transform |
| `BinaryOperator<T>` | `T apply(T t, T u)` | Two-arg, same-type combine |
| `Runnable` | `void run()` | No args, no return |
| `Callable<V>` | `V call() throws Exception` | No args, checked exception allowed |
| `Comparator<T>` | `int compare(T a, T b)` | Ordering |

**Primitive specializations** (`IntFunction`, `ToIntFunction`, `IntPredicate`, `IntSupplier`) exist to avoid boxing in tight loops. Use them when performance matters.

### 7.5 Capturing — effectively final

Lambdas capture local variables, **but only effectively-final ones**:

```java
int x = 10;
Runnable r = () -> System.out.println(x);          // ✅ x never reassigned

int y = 0;
y = 5;                                              // reassigned
Runnable r2 = () -> System.out.println(y);          // ❌ compile error
```

**Why?** The lambda may run after the method returns. If `y` could change, which value would the lambda see? Java requires effectively-final to make the closure's behavior well-defined. If you need mutable shared state, use an array or an instance field.

### 7.6 Lambdas as the modern Strategy

Stage 6 showed Strategy as an interface + implementation class. Lambdas collapse that when the strategy is a **single function**:

```java
// Before:
public interface DiscountStrategy { double apply(double price); }
class TenPercentOff implements DiscountStrategy {
    public double apply(double price) { return price * 0.9; }
}
void checkout(DiscountStrategy s, double price) { ... }

// After:
@FunctionalInterface
interface DiscountStrategy { double apply(double price); }

void checkout(DiscountStrategy s, double price) { ... }

checkout(price -> price * 0.90, 100);        // no class needed
checkout(price -> Math.max(0, price - 20), 100);
```

**When to prefer lambda over a Strategy class:**

- The strategy is a **single method**.
- It doesn't need **state**, or state fits in the capture.
- It's a **one-off** — no need to name it.

**When to prefer a class:**

- Multiple methods.
- Substantial state or fields.
- Reused across the codebase — a named class is clearer.
- Needs to be **tested in isolation** — a lambda is harder to unit test than a class.

### 7.7 Lambdas + streams — the pipeline shape

Streams are the biggest payoff of lambdas. A quick taste; full coverage is a later topic:

```java
List<String> names = List.of("Alice", "Bob", "Charlie", "Dave");

List<String> longNames = names.stream()
    .filter(name -> name.length() > 3)                 // Predicate
    .map(String::toUpperCase)                          // Function
    .sorted()                                          // natural order
    .toList();

// longNames = [ALICE, CHARLIE, DAVE]
```

Every stage of the pipeline is a functional interface. **You're composing anonymous strategies.** This is why lambdas exist in Java — to make stream processing readable.

---

## 8. Exercises

### Exercise A — Correct `equals`/`hashCode`/`toString`

Write a `Money` class with `long cents`, `String currency`. Override all three correctly. Verify in `main`:

- Two equal `Money` values are `equals` **and** have the same `hashCode`.
- They can be looked up in a `HashMap`.
- Two different currencies are not equal.

<details><summary>Solution</summary>

```java
import java.util.Objects;

public final class Money {
    private final long cents;
    private final String currency;

    public Money(long cents, String currency) {
        if (currency == null || currency.isBlank())
            throw new IllegalArgumentException("currency");
        this.cents = cents;
        this.currency = currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return cents == money.cents && Objects.equals(currency, money.currency);
    }

    @Override public int hashCode() { return Objects.hash(cents, currency); }

    @Override public String toString() {
        return String.format("Money{%s %.2f}", currency, cents / 100.0);
    }

    public static void main(String[] args) {
        Money a = new Money(100, "USD");
        Money b = new Money(100, "USD");
        Money c = new Money(100, "EUR");

        System.out.println(a.equals(b));                   // true
        System.out.println(a.hashCode() == b.hashCode());  // true
        System.out.println(a.equals(c));                   // false

        var map = new java.util.HashMap<Money, String>();
        map.put(a, "one dollar");
        System.out.println(map.get(b));                    // "one dollar"
    }
}
```
</details>

---

### Exercise B — Generics — write `maxBy`

Write a generic method `maxBy(List<T> list, Function<T, Integer> key)` that returns the element with the highest integer key. Use `Comparable` and generics correctly. Then write an overload for `List<? extends T>` that reads from a wildcard list without modifying it.

<details><summary>Solution</summary>

```java
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public static <T> T maxBy(List<T> list, Function<T, Integer> key) {
    if (list == null || list.isEmpty())
        throw new IllegalArgumentException("empty");
    T best = list.get(0);
    int bestKey = key.apply(best);
    for (T t : list) {
        int k = key.apply(t);
        if (k > bestKey) { best = t; bestKey = k; }
    }
    return best;
}

// wildcard read-only version — accepts List<Integer>, List<Animal>, etc.:
public static <T> T maxByWildcard(List<? extends T> list, Function<? super T, ? extends Comparable> key) {
    if (list == null || list.isEmpty())
        throw new IllegalArgumentException("empty");
    T best = list.get(0);
    Comparable bestKey = key.apply(best);
    for (T t : list) {
        Comparable k = key.apply(t);
        if (k.compareTo(bestKey) > 0) { best = t; bestKey = k; }
    }
    return best;
}
```
</details>

---

### Exercise C — Wildcards + PECS

Write two methods:

1. `sum(List<? extends Number>)` — reads numbers, sums them as `double`.
2. `addAll(List<? super Integer> dest, List<Integer> src)` — writes integers into `dest`.

Then show **which** of these compile (and why):

```java
List<Integer> ints = List.of(1, 2, 3);
List<Number>  nums = new java.util.ArrayList<>();
List<Object>  objs = new java.util.ArrayList<>();

// (a) sum(ints);
// (b) sum(nums);
// (c) addAll(nums, ints);
// (d) addAll(objs, ints);
// (e) addAll(ints, ints);    // ints is immutable — for the exercise, assume it's mutable
```

<details><summary>Solution</summary>

```java
public static double sum(List<? extends Number> list) {
    double s = 0;
    for (Number n : list) s += n.doubleValue();
    return s;
}

public static void addAll(List<? super Integer> dest, List<Integer> src) {
    dest.addAll(src);
}
```

**Compile results:**

| Call | Result | Reason |
|------|:------:|--------|
| `sum(ints)` | ✅ | `List<Integer>` matches `? extends Number` |
| `sum(nums)` | ✅ | `List<Number>` matches |
| `addAll(nums, ints)` | ✅ | `List<Number>` matches `? super Integer` |
| `addAll(objs, ints)` | ✅ | `List<Object>` matches |
| `addAll(ints, ints)` | ✅ (if mutable) | `List<Integer>` accepts `Integer` |

**Why `sum` needs `extends`** — you can read `Number` out of it. **Why `addAll` needs `super`** — you can write `Integer` into it. **PECS.**
</details>

---

### Exercise D — Records everywhere

Refactor these classes into records:

```java
class Point { final int x, y; /* constructor, getters, equals, hashCode, toString */ }
class Range { final int min, max; /* + validation min <= max */ }
class Person { final String name; final int age; /* + name non-blank */ }
```

Then add a `Person` method `greeting()` and implement `Comparable<Person>` by age.

<details><summary>Solution</summary>

```java
public record Point(int x, int y) { }

public record Range(int min, int max) {
    public Range {
        if (min > max) throw new IllegalArgumentException("min > max");
    }
}

public record Person(String name, int age) implements Comparable<Person> {
    public Person {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        if (age < 0) throw new IllegalArgumentException("age");
    }

    public String greeting() { return "Hi, I'm " + name + " (" + age + ")"; }

    @Override
    public int compareTo(Person other) { return Integer.compare(age, other.age); }
}
```

That's the whole thing — three lines per class plus validation. The compiler generates `equals`, `hashCode`, `toString`, accessors, and the canonical constructor. **Records are the biggest productivity win in modern Java.**
</details>

---

### Exercise E — Enum with state and per-constant behavior

Create an enum `Operation` with `ADD`, `SUBTRACT`, `MULTIPLY`, `DIVIDE`. Each constant implements `int apply(int a, int b)`. Include:

- A `symbol()` method returning `"+"`, `"-"`, `"*"`, `"/"`.
- A static `fromSymbol(String)` factory.
- `DIVIDE` throws `ArithmeticException` on divide-by-zero.

<details><summary>Solution</summary>

```java
public enum Operation {
    ADD      ("+") { @Override public int apply(int a, int b) { return a + b; } },
    SUBTRACT ("-") { @Override public int apply(int a, int b) { return a - b; } },
    MULTIPLY ("*") { @Override public int apply(int a, int b) { return a * b; } },
    DIVIDE   ("/") {
        @Override public int apply(int a, int b) {
            if (b == 0) throw new ArithmeticException("divide by zero");
            return a / b;
        }
    };

    private final String symbol;
    Operation(String symbol) { this.symbol = symbol; }
    public String symbol() { return symbol; }

    public abstract int apply(int a, int b);

    public static Operation fromSymbol(String s) {
        for (Operation op : values()) {
            if (op.symbol.equals(s)) return op;
        }
        throw new IllegalArgumentException("Unknown symbol: " + s);
    }
}

// usage:
Operation.ADD.apply(2, 3);         // 5
Operation.fromSymbol("*").apply(2, 3);   // 6
```
</details>

---

### Exercise F — Exception design

Refactor this to use appropriate exception types. Add a **custom checked exception** for the recoverable failure.

```java
public void withdraw(double amount) {
    if (amount <= 0) throw new RuntimeException("bad amount");
    if (amount > balance) throw new RuntimeException("insufficient");
    balance -= amount;
}
```

Decide which should be **checked** (recoverable) and which **unchecked** (programming error). Add a `getShortfall()` method to the checked exception.

<details><summary>Solution</summary>

```java
// Unchecked — contract violation (programming error):
public class IllegalAmountException extends IllegalArgumentException {
    public IllegalAmountException(double amount) {
        super("Amount must be positive: " + amount);
    }
}

// Checked — the caller CAN recover (try a smaller amount, get more funds):
public class InsufficientFundsException extends Exception {
    private final double shortfall;
    public InsufficientFundsException(double requested, double balance) {
        super("Cannot withdraw " + requested + "; balance is " + balance);
        this.shortfall = requested - balance;
    }
    public double getShortfall() { return shortfall; }
}

public void withdraw(double amount) throws InsufficientFundsException {
    if (amount <= 0) throw new IllegalAmountException(amount);        // programmer bug
    if (amount > balance) throw new InsufficientFundsException(amount, balance);  // recoverable
    balance -= amount;
}

// Caller:
try {
    account.withdraw(150);
} catch (InsufficientFundsException e) {
    System.out.println("Short by " + e.getShortfall());
    // caller can offer to top up, or try a smaller amount
}
```
</details>

---

### Exercise G — Lambda + streams

Given `List<String> names = List.of("Alice", "bob", "Charlie", "dave", "Eve")`:

1. Filter names longer than 3 characters.
2. Convert to uppercase.
3. Sort alphabetically.
4. Collect to a `List<String>`.

Then write the same logic **without streams** (for-loop) and compare readability.

<details><summary>Solution</summary>

```java
import java.util.ArrayList;
import java.util.List;

// Streams:
List<String> result = names.stream()
    .filter(n -> n.length() > 3)
    .map(String::toUpperCase)
    .sorted()
    .toList();

// For-loop:
List<String> result2 = new ArrayList<>();
for (String n : names) {
    if (n.length() > 3) result2.add(n.toUpperCase());
}
result2.sort(String::compareTo);

// Equivalent. Streams read as "what"; for-loop reads as "how".
```
</details>

---

### Exercise H — Anonymous class vs lambda

You have a `Comparator<Person>` that needs to do two things: compare by last name, and if equal, compare by first name. Write it once as an **anonymous class** and once as a **lambda** (composed via `Comparator.thenComparing`). Explain when each is preferable.

<details><summary>Solution</summary>

```java
// Anonymous class:
Comparator<Person> byName = new Comparator<Person>() {
    @Override
    public int compare(Person a, Person b) {
        int last = a.lastName().compareTo(b.lastName());
        return last != 0 ? last : a.firstName().compareTo(b.firstName());
    }
};

// Lambda (composed):
Comparator<Person> byName2 = Comparator
    .comparing(Person::lastName)
    .thenComparing(Person::firstName);
```

**When to prefer anonymous class:** multiple methods, or you need instance state that lambdas can't easily capture, or you're subclassing a class (not an interface). **When to prefer lambda:** single method, stateless, and — even better — composed via `Comparator`'s default methods.
</details>

---

## 9. Self-check

Answer without looking:

**Equals and hashCode:**
1. What is the contract between `equals` and `hashCode`?
2. What happens if you override `equals` but not `hashCode`?
3. Why is the parameter to `equals` `Object`, not the concrete class? What does the compiler do if it's the concrete type?
4. Why is it dangerous to use mutable fields in `equals`/`hashCode`?
5. When is `getClass()` better than `instanceof` in `equals`? When is `instanceof` right?

**Generics:**
6. Why doesn't `List<Dog>` compile as `List<Animal>`?
7. What is the `PECS` rule? Which wildcard for read-only and which for write-only?
8. What is type erasure, and name three things you cannot do because of it.
9. Why are arrays covariant and generics invariant? What runtime error does array covariance allow?
10. Given `List<? extends Number>`, can you add to it? Read from it as what type?

**Records:**
11. What does a record generate automatically?
12. What is the compact constructor, and what is it used for?
13. Can a record be mutated? Extended? Used as a JPA entity?
14. When is a record the wrong choice compared to a normal class?

**Enums:**
15. Are enum constructors `public`, `private`, or `protected`?
16. What is `ordinal()` and why should you never persist it?
17. Can an enum implement an interface? Can it have a method body per constant?
18. What is the difference between `EnumSet` and `HashSet` for an enum?

**Exceptions:**
19. What's the difference between `Error`, `Exception` (checked), and `RuntimeException` (unchecked)?
20. When should you use try-with-resources instead of `finally`? What does the resource need to implement?
21. What does "preserve the cause" mean in exception chaining? Why does it matter?
22. When should an exception be checked vs unchecked?

**Nested classes:**
23. What's the difference between `static class` and `class` inside another class? When is each right?
24. What is an anonymous class? When is it still the right choice in modern Java?

**Lambdas:**
25. What is a functional interface? Name three from `java.util.function`.
26. Why must captured local variables be effectively-final?
27. Compare `s -> s.toUpperCase()` and `String::toUpperCase`. When is the second preferred?
28. When would you prefer an anonymous class over a lambda?

---

## What's next

You now have every tool needed to write idiomatic Java OOP:

- **Stages 1–2:** objects, encapsulation, invariants
- **Stages 3–5:** inheritance, polymorphism, abstraction
- **Stage 6:** composition, patterns, DI, testing seams
- **Stage 7:** the language-specific refinements — `equals`/`hashCode`, generics, records, enums, exceptions, nested classes, lambdas

Stage 7 wasn't just extra features — it filled the **gaps** that make Stage 1–6 code either idiomatic or subtly broken. A `Money` class without correct `equals` isn't a value type. A generic `Box<T>` without wildcards is annoying to callers. An exception hierarchy with raw `RuntimeException` is a debugging nightmare. A class that doesn't use records when it should is 40 lines of boilerplate waiting to be wrong.

**Recommended next steps beyond this curriculum:**

1. **Lambdas + Streams in depth** — the biggest follow-on. `Stream`, `Collectors`, `flatMap`, `reduce`, `Optional`, parallel streams. Streams are the modern Java idiom for collections, and every line is built on Stage 5's functional interfaces.
2. **JUnit 5 + TDD** — write tests before code. This is where Stage 6's seams pay off: fake `EmailSender`s, injected `Clock`s, mocked repositories.
3. **A real project** — build something with persistence (JDBC or Spring Data), an HTTP layer (Spring MVC or Javalin), and dependency injection (Spring or a manual composition root). You'll use every stage — plus the parts of Java this curriculum didn't cover (concurrency, I/O, `Optional`, `var`).
4. **Effective Java (Joshua Bloch)** — the canonical book for "how professionals write Java." Every stage in this curriculum appears there, usually as an Item. Read it after you've internalized Stage 7.
5. **Design patterns, revisit** — after a real project, re-read Stage 6's patterns. They'll click in a new way because you'll have seen the code they prevent.

You've finished the curriculum. **Go build something.** Pick a small project — a CLI tool, a REST API, a game — and apply every stage deliberately. The gaps in your understanding will reveal themselves, and you now have the vocabulary and depth to fill them.

If you want to continue this series, good next topics: **Streams** (functional-style iteration), **Concurrency basics** (`Thread`, `ExecutorService`, `synchronized`, `CompletableFuture`), **Spring/DI in practice**, or a **guided project** (e.g. a mini banking app or a to-do REST API) that puts every stage to work. Just say the word.



<!-- SOURCE: 1.md -->
# File: 1.md

# File: /pragraming/javaCore/thread/1.md

# Java Threads — Step by Step

I'll walk you from "what is a thread" to writing safe, modern multithreaded code. Each step builds on the previous one.

---

## Step 1: What is a Thread?

A **thread** is the smallest unit of execution inside a program. A Java program starts with one thread — the **main thread**. Threads let you do multiple things "at the same time" (concurrently).

**Why use threads?**
- Keep the UI responsive while doing background work
- Use multi-core CPUs
- Handle many network requests at once

**Key idea:** Threads share memory (the heap), but each has its own stack. Sharing memory is powerful *and* dangerous (we'll see why in Step 5).

---

## Step 2: Creating a Thread

There are **two classic ways**, plus a modern lambda way.

### Way 1: Extend `Thread`

```java
class MyThread extends Thread {
    @Override
    public void run() {
        System.out.println("Running in: " + Thread.currentThread().getName());
    }
}

public class Main {
    public static void main(String[] args) {
        MyThread t = new MyThread();
        t.start();   // NOT t.run()!
    }
}
```

### Way 2: Implement `Runnable` (preferred)

```java
class MyTask implements Runnable {
    @Override
    public void run() {
        System.out.println("Running in: " + Thread.currentThread().getName());
    }
}

public class Main {
    public static void main(String[] args) {
        Thread t = new Thread(new MyTask());
        t.start();
    }
}
```

### Way 3: Lambda (modern, concise)

```java
public class Main {
    public static void main(String[] args) {
        Thread t = new Thread(() -> System.out.println("Hello from " + Thread.currentThread().getName()));
        t.start();
    }
}
```

> ⚠️ **Critical:** call `start()`, never `run()` directly. `start()` creates a new thread; `run()` just executes the code on the current thread.

**Why prefer `Runnable`?** Java allows only one superclass, so extending `Thread` blocks you from extending anything else. `Runnable` keeps your class free.

---

## Step 3: Thread Lifecycle & Key Methods

A thread goes through states: `NEW → RUNNABLE → (BLOCKED / WAITING / TIMED_WAITING) → TERMINATED`.

The methods you'll actually use:

```java
Thread t = new Thread(() -> {
    try {
        Thread.sleep(2000);               // pause 2s (throws InterruptedException)
    } catch (InterruptedException e) {
        System.out.println("Interrupted!");
        return;                            // good practice: stop cleanly
    }
    System.out.println("Done sleeping");
});

t.start();
t.join();                                  // main thread waits until t finishes
System.out.println("Main continues");
```

| Method | What it does |
|---|---|
| `start()` | Launch the thread |
| `join()` | Wait for a thread to finish |
| `sleep(ms)` | Pause current thread (static) |
| `interrupt()` | Signal a thread to stop; causes `InterruptedException` in blocking calls |
| `Thread.currentThread()` | Reference to the running thread (static) |
| `isAlive()` | Is it still running? |

---

## Step 4: The Problem — Race Conditions

When threads share mutable data, results become unpredictable.

```java
class Counter {
    int count = 0;
    void increment() { count++; }     // NOT atomic!
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Counter c = new Counter();
        Runnable task = () -> {
            for (int i = 0; i < 100_000; i++) c.increment();
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start(); t2.start();
        t1.join();  t2.join();

        System.out.println(c.count);   // Expect 200000, often get less!
    }
}
```

Why? `count++` is actually **three steps**: read → add → write. Threads interleave between steps and overwrite each other. This is a **race condition**.

---

## Step 5: Fix It with `synchronized`

`synchronized` ensures only one thread at a time executes a block, using a **lock** (monitor).

### Synchronized method

```java
class Counter {
    private int count = 0;

    synchronized void increment() {   // locks on `this`
        count++;
    }

    synchronized int getCount() { return count; }
}
```

### Synchronized block (finer-grained, better performance)

```java
class Counter {
    private int count = 0;
    private final Object lock = new Object();

    void increment() {
        synchronized (lock) {          // only this block is locked
            count++;
        }
    }
}
```

**Rules to remember:**
- `synchronized` instance method → locks on `this`
- `synchronized static` method → locks on the `Class` object
- Threads must lock on the **same object** to be mutually excluded

---

## Step 6: `volatile` and Atomics

### `volatile` — visibility, not atomicity

```java
class Flag {
    volatile boolean running = true;   // other threads see writes immediately
}
```

`volatile` guarantees a thread sees the latest value. It does **not** make `count++` safe.

### `AtomicInteger` — lock-free, thread-safe counters

```java
import java.util.concurrent.atomic.AtomicInteger;

class Counter {
    private final AtomicInteger count = new AtomicInteger(0);

    void increment() { count.incrementAndGet(); }   // atomic
    int getCount()   { return count.get(); }
}
```

Use `Atomic*` classes for simple counters and flags; they're usually faster than `synchronized`.

---

## Step 7: Deadlock (what to avoid)

Deadlock happens when two threads each hold a lock the other needs — forever.

```java
Object lockA = new Object();
Object lockB = new Object();

Thread t1 = new Thread(() -> {
    synchronized (lockA) {
        sleep(100);
        synchronized (lockB) { System.out.println("t1 done"); }
    }
});

Thread t2 = new Thread(() -> {
    synchronized (lockB) {
        sleep(100);
        synchronized (lockA) { System.out.println("t2 done"); }
    }
});
// Both threads hang forever.
```

**Prevention:** always acquire locks in the **same order** across all threads, and keep lock scopes small.

---

## Step 8: Thread Pools & `ExecutorService` (the modern way)

Creating a new thread per task is expensive. Use a **thread pool** instead.

```java
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(4);  // 4 worker threads

        for (int i = 0; i < 10; i++) {
            int taskId = i;
            pool.submit(() -> System.out.println("Task " + taskId + " on " + Thread.currentThread().getName()));
        }

        pool.shutdown();   // stop accepting new tasks; existing ones finish
    }
}
```

Common factories: `newFixedThreadPool(n)`, `newCachedThreadPool()`, `newSingleThreadExecutor()`.

> 💡 Always `shutdown()` the pool, or your app may never exit.

---

## Step 9: Getting Results with `Callable` + `Future`

`Runnable` can't return a value. `Callable<T>` can.

```java
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        Callable<Integer> task = () -> {
            Thread.sleep(1000);
            return 42;
        };

        Future<Integer> future = pool.submit(task);

        System.out.println("Doing other work...");
        int result = future.get();      // blocks until result is ready
        System.out.println("Result: " + result);

        pool.shutdown();
    }
}
```

`Future` also gives you `isDone()`, `cancel()`, and `get(timeout, unit)`.

---

## Step 10: Best Practices ✅

1. **Prefer executors over raw `Thread`.** Let the pool manage threads.
2. **Minimize shared mutable state.** If you can avoid sharing, do.
3. **Prefer immutability.** `final` fields, immutable objects, no shared mutability = no locks needed.
4. **Use `Atomic*` or `synchronized` — but know which you need.** `volatile` alone won't make compound operations safe.
5. **Keep synchronized blocks small.** Don't do I/O or long work while holding a lock.
6. **Never swallow `InterruptedException`.** Either rethrow or restore the interrupt flag with `Thread.currentThread().interrupt()`.
7. **For complex coordination**, learn `java.util.concurrent`: `CountDownLatch`, `Semaphore`, `BlockingQueue`, `CompletableFuture`.
8. **Test under stress** — run your concurrency code many times; race conditions are intermittent.

---

## Quick Cheat Sheet

| Need | Use |
|---|---|
| Run code in background | `ExecutorService.submit(Runnable)` |
| Return a value | `Callable<T>` + `Future<T>` |
| Safe counter | `AtomicInteger` |
| Visibility across threads | `volatile` |
| Protect a critical section | `synchronized` block |
| Producer/consumer | `BlockingQueue` |
| Wait for N tasks | `CountDownLatch` / `invokeAll` |
| Combine async results | `CompletableFuture` |

---

**Suggested next steps:** try the Step 4 example, break it (see the wrong count), fix it with `synchronized`, then with `AtomicInteger`. Then rewrite Step 8 using `CompletableFuture`. That progression covers 90% of what you'll need in real code.

Want me to go deeper into any step — e.g., `CompletableFuture`, `BlockingQueue`, or how `synchronized` works under the hood (monitors & happens-before)?



<!-- SOURCE: 2.md -->
# File: 2.md

# File: /pragraming/javaCore/thread/2.md

# Deep Dive: `CompletableFuture` — Step by Step

Great choice to go deep. I'll pick **`CompletableFuture`** because:
- It builds on `ExecutorService`, `Future`, and `Callable` (Steps 8–9)
- It's what modern Java code actually uses
- It's where most people get confused, so learning it properly pays off

We'll go from zero to chaining, combining, error handling, and custom executors.

---

## Part 0: Why `CompletableFuture`?

`Future<T>` from Step 9 has **three big limitations**:

1. **`get()` blocks.** You can't say "when it's done, do X."
2. **No chaining.** You can't easily say "then transform the result, then use it elsewhere."
3. **No error handling.** If the task throws, you only find out when `get()` throws `ExecutionException`.

`CompletableFuture<T>` fixes all three. It's a **promise**: "I don't have the value yet, but I'll let you know when I do — and here's what to do with it."

---

## Part 1: Creating a `CompletableFuture`

### 1a. From a value you already have

```java
CompletableFuture<String> cf = CompletableFuture.completedFuture("hello");
System.out.println(cf.get());   // hello  (already done)
```

### 1b. From a task (async)

```java
// Runs on the common ForkJoinPool
CompletableFuture<String> cf1 = CompletableFuture.supplyAsync(() -> "computed value");

// Runs a task that returns nothing
CompletableFuture<Void> cf2 = CompletableFuture.runAsync(() -> System.out.println("fire and forget"));
```

`supplyAsync` = returns a value. `runAsync` = returns nothing.

> ⚠️ The default pool is `ForkJoinPool.commonPool()`. Fine for CPU work, **bad for blocking I/O** (more on that in Part 8).

### 1c. From your own `ExecutorService`

```java
ExecutorService pool = Executors.newFixedThreadPool(4);
CompletableFuture<String> cf = CompletableFuture.supplyAsync(() -> "hi", pool);
```

---

## Part 2: The Core Idea — Chaining with `thenApply`

This is the "then" of the promise.

```java
CompletableFuture<Integer> result =
    CompletableFuture.supplyAsync(() -> 10)          // 10
        .thenApply(n -> n * 2)                       // 20
        .thenApply(n -> n + 1);                      // 21

System.out.println(result.get());   // 21
```

Read it as: *"Compute 10, **then apply** ×2, **then apply** +1."*

- `thenApply` **transforms** the result.
- The **next stage starts automatically** as soon as the previous finishes. No `get()` in between.
- Each `then*` returns a **new** `CompletableFuture`. The original is never mutated.

### `thenApply` vs `thenApplyAsync`

| Method | Where does the function run? |
|---|---|
| `thenApply(fn)` | Same thread that completed the previous stage |
| `thenApplyAsync(fn)` | A thread from the pool (common pool by default) |

Rule of thumb: if the function is **cheap** (a quick transform), use `thenApply`. If it's **expensive or blocking**, use `thenApplyAsync` with your own executor.

---

## Part 3: `thenAccept` and `thenRun` — Endpoints

Sometimes you don't need to return a value; you just want to *consume* the result.

```java
CompletableFuture.supplyAsync(() -> "world")
    .thenApply(s -> "hello " + s)          // returns String
    .thenAccept(s -> System.out.println(s));   // consumes, returns void
// prints: hello world
```

| Method | Input | Returns |
|---|---|---|
| `thenApply(fn)` | previous value | `CompletableFuture<R>` (new value) |
| `thenAccept(consumer)` | previous value | `CompletableFuture<Void>` |
| `thenRun(runnable)` | **nothing** | `CompletableFuture<Void>` |

---

## Part 4: Combining Two Independent Futures

This is where `CompletableFuture` really shines.

### 4a. `thenCombine` — combine two results

```java
CompletableFuture<Integer> a = CompletableFuture.supplyAsync(() -> 10);
CompletableFuture<Integer> b = CompletableFuture.supplyAsync(() -> 32);

CompletableFuture<Integer> sum = a.thenCombine(b, (x, y) -> x + y);
System.out.println(sum.get());   // 42
```

Both futures run **in parallel**. `thenCombine` fires when **both** finish, then merges them.

### 4b. `thenCompose` — chain dependent futures (the "flatMap")

Careful — this trips up everyone. Suppose you have a function that **itself returns a `CompletableFuture`**:

```java
CompletableFuture<User> fetchUser(int id)     { /* async */ }
CompletableFuture<Order> fetchOrder(User u)   { /* async */ }
```

If you use `thenApply`, you get `CompletableFuture<CompletableFuture<Order>>` — ugly and unusable. Use `thenCompose` to **flatten**:

```java
CompletableFuture<Order> order =
    fetchUser(42)
        .thenCompose(user -> fetchOrder(user));   // flattened
```

**Mental model:**

| You want to... | Use |
|---|---|
| transform the value | `thenApply` |
| transform **into another future** and flatten | `thenCompose` |
| combine **two** separate futures | `thenCombine` |

This is exactly `map` vs `flatMap` from streams / Optional.

---

## Part 5: Running Many Futures — `allOf` and `anyOf`

### 5a. `allOf` — wait for all of them

```java
CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> "A");
CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> "B");
CompletableFuture<String> f3 = CompletableFuture.supplyAsync(() -> "C");

CompletableFuture<Void> all = CompletableFuture.allOf(f1, f2, f3);

all.thenRun(() -> {
    // all three are done
    System.out.println(f1.join() + f2.join() + f3.join());   // ABC
});
```

Important: `allOf` returns `CompletableFuture<Void>` — you lose the types. You have to `join()` each one afterward to collect results.

### 5b. `anyOf` — wait for the first one

```java
CompletableFuture<Object> any =
    CompletableFuture.anyOf(
        CompletableFuture.supplyAsync(() -> { sleep(300); return "slow"; }),
        CompletableFuture.supplyAsync(() -> { sleep(100); return "fast"; })
    );

System.out.println(any.get());   // fast
```

Great for "whichever mirror responds first" scenarios.

---

## Part 6: Error Handling — the Three Tools

Without handling, an exception inside a stage **propagates to every later stage**. `get()` / `join()` throws.

### 6a. `exceptionally` — recover with a default

```java
CompletableFuture<Integer> cf =
    CompletableFuture.supplyAsync(() -> {
        if (true) throw new RuntimeException("boom");
        return 1;
    })
    .exceptionally(ex -> {
        System.out.println("Caught: " + ex.getMessage());
        return -1;
    });

System.out.println(cf.get());   // -1
```

### 6b. `handle` — runs whether success or failure

`handle` gets **both** the result **and** the throwable. This is more flexible:

```java
CompletableFuture<Integer> cf =
    CompletableFuture.supplyAsync(() -> 10)
        .handle((value, ex) -> {
            if (ex != null) return -1;
            return value * 2;
        });
// 20
```

### 6c. `whenComplete` — observe without changing

```java
CompletableFuture<Integer> cf =
    CompletableFuture.supplyAsync(() -> 10)
        .whenComplete((value, ex) -> {
            System.out.println("Result: " + value + ", ex: " + ex);
        });
// value still 10 downstream
```

| Method | On success | On failure | Can change result? |
|---|---|---|---|
| `exceptionally` | skipped | recover | yes |
| `handle` | value | throwable | yes |
| `whenComplete` | value | throwable | **no** (passes through) |

---

## Part 7: A Realistic Pipeline Example

Let's put it all together. Scenario:

1. Fetch user by ID (async)
2. Fetch their orders (depends on user)
3. Validate the total
4. Fall back to a default order if anything fails
5. Print the result

```java
record User(int id, String name) {}
record Order(int userId, double amount) {}

CompletableFuture<User> fetchUser(int id) {
    return CompletableFuture.supplyAsync(() -> new User(id, "Alice"));
}

CompletableFuture<Order> fetchOrder(User user) {
    return CompletableFuture.supplyAsync(() -> new Order(user.id(), 99.99));
}

public void runPipeline() {
    CompletableFuture<Order> pipeline =
        fetchUser(42)
            .thenCompose(this::fetchOrder)                 // user -> order
            .thenApply(order -> {                          // transform
                if (order.amount() < 0) throw new IllegalStateException("bad amount");
                return order;
            })
            .exceptionally(ex -> {                         // fallback
                System.out.println("Fallback: " + ex.getMessage());
                return new Order(-1, 0.0);
            });

    pipeline.thenAccept(o -> System.out.println("Got order: " + o));
    pipeline.join();   // wait for demo
}
```

Notice the flow: **compose → apply → recover → consume**. This is the shape of most real pipelines.

---

## Part 8: Executors — The Rule Everyone Gets Wrong

The default `ForkJoinPool.commonPool()` is sized to `CPU cores - 1` and **must not** run blocking code (I/O, `Thread.sleep`, DB calls). If you block all pool threads, the whole JVM's parallel streams and other `CompletableFuture`s stall.

**Rule:** pass your own executor whenever the work might block.

```java
ExecutorService ioPool = Executors.newFixedThreadPool(50);   // or virtual-thread pool on Java 21+

CompletableFuture<String> cf =
    CompletableFuture.supplyAsync(() -> readFromDatabase(), ioPool)
        .thenApplyAsync(this::parse, ioPool)
        .thenApplyAsync(this::transform, ioPool);
```

On **Java 21+** with virtual threads:

```java
ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();
```

— and blocking is fine, because virtual threads are cheap.

---

## Part 9: `join()` vs `get()`

| Method | Throws | Notes |
|---|---|---|
| `get()` | **checked** (`ExecutionException`, `InterruptedException`) | for external callers |
| `join()` | **unchecked** (`CompletionException`) | convenient inside pipelines |

Both **block** until done. In async code, try to avoid blocking calls entirely and let the chain continue asynchronously. Only call `join()` at the very edges of your program (e.g., `main`, a test, or a servlet handler that has no choice).

---

## Part 10: Common Pitfalls 🚨

1. **Not capturing the returned future.** `cf.thenApply(...)` returns a *new* future. If you discard it, nothing is "chained" and errors in that stage go unreported.
   ```java
   cf.thenApply(f);           // ❌ result discarded
   CompletableFuture<?> next = cf.thenApply(f);  // ✅
   ```

2. **Using `thenApply` where the function returns a future.** Leads to nested `CompletableFuture<CompletableFuture<...>>`. Use `thenCompose`.

3. **Blocking common pool.** Use a dedicated executor for I/O.

4. **Swallowing exceptions.** `exceptionally` / `handle` recover, but if you never inspect the throwable, you'll never know a stage failed. Log it.

5. **Over-parallelizing tiny tasks.** Futures have overhead. Chaining five trivial `thenApply`s on the same pool gives little benefit and hurts readability — keep chains meaningful.

6. **Forgetting that `allOf` returns `Void`.** Don't be surprised `allOf(...).thenApply(v -> v.something())` doesn't compile — you must `join()` individual futures yourself.

---

## Cheat Sheet — Which Method Do I Use?

| Goal | Method |
|---|---|
| Start an async task that returns a value | `supplyAsync` |
| Start an async task with no return | `runAsync` |
| Transform result | `thenApply` |
| Transform into another future (flatten) | `thenCompose` |
| Consume result, return nothing | `thenAccept` |
| Run something after, ignore result | `thenRun` |
| Combine **two** futures | `thenCombine` |
| Wait for **many** futures | `allOf` |
| Wait for the **first** of many | `anyOf` |
| Recover from an error | `exceptionally` |
| Handle success *or* failure | `handle` |
| Observe without changing | `whenComplete` |
| Block for the result | `join` (unchecked) / `get` (checked) |

---

## Practice Path — Do These in Order

1. **Warm-up:** `supplyAsync(() -> 5).thenApply(n -> n * n).thenAccept(System.out::println)` — see 25.
2. **`thenCompose`:** simulate `fetchUser` returning a `CompletableFuture`, then `fetchOrder(user)` also returning one. Chain them.
3. **Combine:** fire three `supplyAsync` tasks returning numbers, use `thenCombine` twice to sum them.
4. **`allOf`:** fire 5 tasks, collect results with `.join()`, sum them.
5. **Error path:** throw inside a stage; make sure `.exceptionally(ex -> -1)` still gives you a downstream result.
6. **Pipeline:** build the `fetchUser → fetchOrder → validate → fallback` chain from Part 7 and run it twice — once succeeding, once with a thrown exception.

Try those, and if you want, tell me which one you get stuck on — I can walk through debugging any stage. Or if you'd rather go deeper on a *different* topic next (**`synchronized` under the hood / happens-before**, **`BlockingQueue` and producer-consumer**, or **virtual threads in Java 21+**), just say which and I'll do the same deep-dive treatment.

