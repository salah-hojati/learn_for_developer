<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# تفاوت `COPY` و `ADD` در Dockerfile

## خلاصه در یک خط

`COPY` فقط کپی میکند. `ADD` همان کپی را میکند **بهعلاوهٔ** دو قابلیت اضافه: استخراج خودکار آرشیوهای tar محلی، و دانلود از URL. به همین دلیل تقریباً همیشه `COPY` انتخاب درستتری است.

---

## جدول مقایسه

| ویژگی | `COPY` | `ADD` |
|---|---|---|
| کپی فایل/دایرکتوری از build context | ✅ | ✅ |
| کپی از stage دیگر (`--from=`) | ✅ | ✅ |
| `--chown` / `--chmod` | ✅ (chown از 17.09، chmod از 20.10) | ✅ (همان نسخهها) |
| استخراج خودکار tar محلی (`.tar`, `.tar.gz`, `.tgz`, `.tar.bz2`, `.tar.xz`) | ❌ | ✅ |
| دانلود از URL (`http://`, `https://`) | ❌ | ✅ (بدون استخراج) |
| استخراج tar دانلودشده از URL | ❌ | ❌ (دام رایج! باید دو مرحله کنید) |
| شفافیت رفتار | بالا | پایینتر (رفتار ضمنی دارد) |
| توصیهٔ رسمی Docker | پیشفرض | فقط در موارد خاص |

---

## `COPY` — رفتار ساده و قابل پیشبینی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
COPY package.json package-lock.json /app/
COPY src/ /app/src/
COPY --chown=app:app config/ /app/config/
COPY --from=builder /app/build /usr/share/nginx/html
```

</div>


قواعد مهم مقصد:
- اگر `<dest>` با `/` تمام شود یا دایرکتوری موجود باشد → محتوای منبع داخل آن ریخته میشود.
- اگر `<dest>` وجود نداشته باشد و با `/` تمام نشود → بهعنوان نام فایل/دایرکتوری در نظر گرفته میشود.
- منبع فقط از **build context** خوانده میشود؛ نمیتوانید `COPY ../foo` بزنید (باید context را بزرگتر کنید).

---

## `ADD` — سه چیز اضافه

### ۱. استخراج خودکار tar محلی

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
ADD app.tar.gz /app/     # محتوای آرشیو در /app/ باز میشود، خود فایل tar.gz کپی نمیشود
```

</div>


تشخیص آرشیو بر اساس **محتوا** انجام میشود نه پسوند فایل. فقط فرمتهای tar (و مشتقات gzip/bzip2/xz) پشتیبانی میشوند — فایل `.zip` استخراج **نمیشود**.

### ۲. دانلود از URL

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
ADD https://example.com/tool.tar.gz /usr/local/bin/
```

</div>


نکات ریز اما مهم:
- فایل فقط **دانلود** میشود، استخراج نمیشود (این پرتکرارترین اشتباه است).
- مجوز فایل **`600`** میشود، نه چیزی که انتظار دارید → معمولاً باید بعدش `RUN chmod +x` بزنید.
- `mtime` ست نمیشود (بهتر است برای قابلیت تکرارپذیری از `--checksum` استفاده کنید).
- بدون بررسی امضا/چکسام دانلود میکند؛ `ADD --checksum=sha256:...` را میتوانید بدهید، ولی BuildKit از آنتیباز این را بهتر پشتیبانی میکند.

### ۳. رفتارهای جانبی دیگر
- `ADD` با URL میتواند cache را بر اساس هدر `Last-Modified` سرور بشکند → بیلدهای غیرقابلتکرار.
- در مورد tar محلی، `--chown` روی محتوای استخراجشده اعمال میشود (نکتهٔ خوبی است).

---

## دامهای رایج `ADD`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ نیت: دانلود و باز کردن همزمان — کار نمیکند
ADD https://example.com/app.tar.gz /app/

# ✅ دو مرحله
ADD https://example.com/app.tar.gz /tmp/app.tar.gz
RUN tar -xzf /tmp/app.tar.gz -C /app && rm /tmp/app.tar.gz
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ نیت: دانلود یک اسکریپت اجرایی
ADD https://get.example.com/install.sh /usr/local/bin/install
RUN install --version        # Permission denied! فایل 600 است

# ✅ بهتر: چون کش هم قابل کنترلتر میشود
RUN curl -fsSL -o /usr/local/bin/install https://get.example.com/install.sh \
 && chmod +x /usr/local/bin/install
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ ADD برای کپی ساده — خوانندهٔ Dockerfile را گیج میکند
ADD . /app
# ✅
COPY . /app
```

</div>


---

## قانون طلایی

> **همیشه `COPY` بنویسید، مگر اینکه واقعاً به استخراج خودکار یک tar محلی نیاز داشته باشید.**

دلایل:
1. **قصد صریح**: هر کسی `COPY` را میخواند میداند چه اتفاقی میافتد؛ `ADD` رفتار ضمنی دارد.
2. **کش قابل پیشبینی**: `ADD` با URL میتواند بیلد را غیرقابلتکرار کند.
3. **کاهش سطح حمله**: استخراج خودکار آرشیو و دانلود بدون چکسام، سطح حملهٔ supply-chain را بالا میبرد.
4. **ابزارها**: linters (مثل Hadolint با قاعدهٔ `DL3020`) استفاده از `ADD` برای کپی ساده را هشدار میدهند.

---

## چه زمانی `ADD` واقعاً مناسب است؟

| سناریو | انتخاب |
|---|---|
| کپی کد/کانفیگ داخل ایمیج | `COPY` |
| کپی از stage دیگر در multi-stage build | `COPY --from=...` |
| باز کردن یک tar محلی که از قبل در context دارید و نمیخواهید لایهٔ اضافه بسازید | `ADD app.tar.gz /app/` |
| دانلود فایل در بیلد | `RUN curl/wget` (کنترل چکسام، مجوز، کش) — یا `ADD` با `--checksum` در BuildKit |
| باز کردن zip | `RUN unzip` (چون `ADD` zip را باز نمیکند) |

**نکتهٔ multi-stage:** اگر فقط میخواهید از یک ایمیج چیزی بردارید، `COPY --from=image:tag /path /dest` بهترین گزینه است — سبکتر و شفافتر از `ADD` با URL.
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
