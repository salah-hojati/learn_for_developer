<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# تفاوت `CMD` و `ENTRYPOINT` در Dockerfile

## خلاصه در یک خط

`ENTRYPOINT` **برنامهٔ اجرایی** است (سختتر override میشود)؛ `CMD` **آرگومانهای پیشفرض** برای آن است (بهراحتی با `docker run` جایگزین میشود). ترکیب درست: `ENTRYPOINT` برای دستور اصلی، `CMD` برای پارامترهای پیشفرض.

---

## جدول مقایسه

| ویژگی | `CMD` | `ENTRYPOINT` |
|---|---|---|
| نقش | دستور/آرگومان پیشفرض | برنامهٔ اصلی کانتینر |
| override با `docker run image <args>` | ✅ کاملاً جایگزین میشود | ❌ فقط **بهعنوان آرگومان اضافه میشود** |
| override واقعی | — | `docker run --entrypoint=<new> image` |
| اگر دیگری وجود داشته باشد | آرگومان پیشفرض برای `ENTRYPOINT` میشود | دستور اجرا میشود و `CMD` آرگومانهایش میشود |
| چند بار در Dockerfile | فقط آخری اعمال میشود | فقط آخری اعمال میشود |
| فرم shell vs exec | هردو (فرم shell توصیه نمیشود) | هردو (تقریباً همیشه باید exec باشد) |
| کاربرد رایج | آرگومان پیشفرض (پورت، flag، مسیر کانفیگ) | خود برنامه (`java`, `nginx`, `python`, اسکریپت entrypoint) |
| نگاشت در Kubernetes | `args` | `command` |

---

## فرم shell vs exec — قبل از هر چیز

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ فرم shell: /bin/sh -c "..." بهعنوان PID 1 اجرا میشود
CMD java -jar app.jar

# ✅ فرم exec: خود java بهعنوان PID 1 اجرا میشود
CMD ["java", "-jar", "app.jar"]
```

</div>


تفاوتهای عملی:

| | فرم shell | فرم exec |
|---|---|---|
| PID 1 | `sh -c` است، نه برنامهٔ شما | برنامهٔ شما |
| دریافت `SIGTERM` و خاموشی graceful | ❌ به برنامه نمیرسد (K8s مشکل پیدا میکند) | ✅ |
| Exit code برنامه | از shell منتقل میشود (بههمریختگی) | مستقیم |
| Expansion متغیرهای محیطی (`$HOME`) | ✅ shell انجام میدهد | ❌ literal پاس داده میشود |
| تله کردن signal، zombie reaping | ❌ | با tini/`--init` درست است |

نکتهٔ مهم: در فرم exec، `CMD ["echo", "$HOME"]` **عیناً** رشتهٔ `$HOME` را چاپ میکند. اگر expansion لازم دارید یا wrapper script بنویسید، یا از فرم shell استفاده کنید (با خطر signal).

---

## قوانین ترکیب (دقیقاً چطور کار میکند)

### حالت ۱: فقط `CMD`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
CMD ["java", "-jar", "app.jar"]
```

</div>


- `docker run image` → `java -jar app.jar`
- `docker run image --port=9090` → **کل CMD جایگزین میشود**؛ نتیجه: `--port=9090` بهعنوان executable تلاش میکند اجرا شود → خطا!
- برای override درست باید کل دستور را دوباره بنویسید: `docker run image java -jar app.jar --port=9090`

### حالت ۲: فقط `ENTRYPOINT`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
ENTRYPOINT ["java", "-jar", "app.jar"]
```

</div>


- `docker run image` → `java -jar app.jar`
- `docker run image --port=9090` → `java -jar app.jar --port=9090` ✅ (آرگومان **اضافه** میشود)
- برای override خود برنامه: `docker run --entrypoint=/bin/bash image`

### حالت ۳: ترکیب — بهترین الگو

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--port=8080", "--profile=prod"]
```

</div>


| دستور | اجرای نهایی |
|---|---|
| `docker run image` | `java -jar app.jar --port=8080 --profile=prod` |
| `docker run image --port=9090` | `java -jar app.jar --port=9090` (⚠️ کل CMD جایگزین میشود، نه فقط یک flag) |
| `docker run --entrypoint=/bin/bash image` | `bash --port=8080 --profile=prod` |

**نکتهٔ ریز اما مهم:** `docker run image --port=9090` **همهٔ** CMD را جایگزین میکند؛ پس اگر چند آرگومان پیشفرض داشتید، آنهای دیگر را از دست میدهید. اگر میخواهید فقط یکی را عوض کنید و بقیه بمانند، اینطور Dockerfile بنویسید که CMD را آرگومانهای مستقل نگیرید و از env var برای پیشفرضهای قابل override استفاده کنید.

---

## الگوی `entrypoint.sh` (رایج و توصیهشده)

الگوی استاندارد برای imageهای قابل تنظیم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
COPY entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh

ENTRYPOINT ["/entrypoint.sh"]
CMD ["java", "-jar", "app.jar"]
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
#!/bin/sh
set -e
echo "Starting with args: $@"
# آمادهسازی: مایگریشن، تولید کانفیگ از env، انتظار برای دیتابیس، ...
exec "$@"     # ← حیاتی: exec باعث میشود java جایگزین sh شود و PID 1 شود
```

</div>


چرا `exec "$@"` حیاتی است:
- بدون `exec`، `sh` بهعنوان PID 1 باقی میماند → `SIGTERM` به `java` نمیرسد → K8s بعد از grace period با `SIGKILL` میکشد → خاموشی غیرتمیز، از دست رفتن درخواستها.
- با `exec`، `java` جایگزین `sh` میشود، PID 1 میشود، signal درست میرسد.

با این الگو:
- `docker run image` → `java -jar app.jar`
- `docker run image --server.port=9090` → `java -jar app.jar --server.port=9090`
- `docker run --entrypoint=/bin/bash image` → shell تعاملی

---

## نگاشت Kubernetes (خیلی پرتکرار در مصاحبه/کار)

| Dockerfile | Kubernetes Pod spec |
|---|---|
| `ENTRYPOINT ["java", "-jar", "app.jar"]` | `command: ["java", "-jar", "app.jar"]` |
| `CMD ["--port=8080"]` | `args: ["--port=8080"]` |

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
# معادل Dockerfile بالا
command: ["java", "-jar", "app.jar"]
args: ["--port=8080"]
```

</div>


- K8s `command` → ENTRYPOINT را override میکند
- K8s `args` → CMD را override میکند
- اگر فقط `args` بدهید و ایمیج ENTRYPOINT داشته باشد → ENTRYPOINT + args اجرا میشود (دقیقاً مثل `docker run`)
- اگر فقط `command` بدهید و ایمیج CMD داشته باشد → **CMD اجرا نمیشود** (چون CMD آرگومان ENTRYPOINT اصلی بود، نه `command` جدید)

---

## دامهای رایج

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ فرم shell: SIGTERM به java نمیرسد
CMD java -jar app.jar

# ✅
CMD ["java", "-jar", "app.jar"]
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ فقط CMD: با docker run image --flag کاربر ممکن است انتظار داشته باشد flag اضافه شود
CMD ["java", "-jar", "app.jar"]
# docker run image --flag → خطا: "--flag" executable نیست

# ✅ ENTRYPOINT + CMD
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--port=8080"]
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ فرم shell برای ENTRYPOINT + CMD → آرگومانهای CMD بهشکل عجیب به $0/$@ میروند
ENTRYPOINT java -jar app.jar
CMD ["--port=8080"]

# ✅ فرم exec
ENTRYPOINT ["java", "-jar", "app.jar"]
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ expansion در فرم exec کار نمیکند
CMD ["echo", "$HOME"]        # چاپ میکند: $HOME

# ✅
CMD ["sh", "-c", "echo $HOME"]    # ولی دوباره sh به PID 1 میآید
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ❌ چند ENTRYPOINT/CMD — فقط آخری اعمال میشود، قبلیها بیصدا نادیده گرفته میشوند
CMD ["echo", "one"]
CMD ["echo", "two"]          # فقط این اجرا میشود
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```dockerfile
# ⚠️ اگر zombie process دارید یا signal forwarding مطمئن میخواهید
# از --init استفاده کنید یا tini را در ایمیج بگذارید
ENTRYPOINT ["/sbin/tini", "--", "java", "-jar", "app.jar"]
# یا: docker run --init image
```

</div>


---

## قانون طلایی

> **`ENTRYPOINT` = برنامه، `CMD` = آرگومانهای پیشفرض. هر دو را در فرم exec بنویسید.**

- image یک برنامۀ **مشخص** است → `ENTRYPOINT` + `CMD` برای پیشفرضها.
- image **فقط یک محیط** است (مثلاً `ubuntu`, `python`) و کاربر خودش دستور میدهد → فقط `CMD` (یا حتی هیچکدام → ورودی `docker run`).
- همیشه `exec "$@"` در entrypoint script، یا tini/`--init` برای PID 1 سالم.
- در K8s بهخاطر داشته باشید: `command` → `ENTRYPOINT`، `args` → `CMD`. این نگاشت کلید تشخیص override درست است.
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
