<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">


در ادامه برای **هر سوال** یک پاسخ کوتاه حدوداً ۳۰ ثانیه‌ای (۶۰–۸۰ کلمه) آمده است. شماره‌ها با لیست سوالات قبلی مطابقت دارند.

---

## ۱) Java EE: JPA / EJB / JSF

**۱. چرخه حیات Entity در JPA:**
«Entity چهار حالت دارد: New، Managed، Detached و Removed. با `persist` وارد Managed می‌شود و تغییراتش ردیابی می‌شود. با خروج از Context Detached می‌شود و با `remove` علامت حذف می‌خورد. در flush بعدی تغییرات به دیتابیس اعمال می‌شود.»

**۲. persist/merge/refresh/detach:**
«`persist` برای Entity جدید و Managed کردن آن است. `merge` نسخه Detached را کپی و Managed برمی‌گرداند، مناسب update. `refresh` مقادیر را از DB دوباره می‌خواند و تغییرات محلی را دور می‌ریزد. `detach` هم Entity را از Context خارج می‌کند تا دیگر ردیابی نشود.»

**۳. Persistence Context و flush:**
«یک cache سطح اول در محدوده تراکنش است که Entityهای Managed را نگه می‌دارد. flush یعنی همگام‌سازی تغییرات با دیتابیس؛ در commit، قبل از query وابسته یا با فراخوانی صریح انجام می‌شود. البته flush به معنای ارسال SQL است، نه commit تراکنش.»

**۴. مشکل N+1:**
«وقتی یک query برای والد و به ازای هر رکورد یک query برای فرزند اجرا شود رخ می‌دهد. با لاگ SQL، آمار Hibernate یا APM تشخیص می‌دهم. راه‌حل join fetch، EntityGraph، BatchSize یا projection است.»

**۵. LAZY و EAGER:**
«LAZY رابطه را فقط هنگام دسترسی load می‌کند و پیش‌فرض collectionهاست. EAGER همیشه همراه والد load می‌شود و می‌تواند query اضافی و افت performance ایجاد کند. EAGER فقط برای داده کوچک و همیشه موردنیاز مناسب است.»

**۶. Locking:**
«Optimistic با فیلد version کار می‌کند و در تعارض exception می‌دهد؛ مناسب concurrent بالا و تعارض کم. Pessimistic با lock دیتابیس از تعارض قطعی جلوگیری می‌کند ولی throughput را کم می‌کند. انتخاب بر اساس میزان تعارض و حساسیت داده است.»

**۷. JPQL / Criteria / Native:**
«JPQL خواناتر و portable است و برای query ثابت مناسب. Criteria برای query داینامیک و type-safe استفاده می‌شود. Native هم برای SQL خاص Oracle یا بهینه‌سازی دستی است، ولی به دیتابیس وابسته می‌شود.»

**۸. انواع EJB:**
«Stateless بین درخواست‌ها state نگه نمی‌دارد و پرکاربردترین است. Stateful state یک کلاینت را در طول session نگه می‌دارد. Singleton یک نمونه مشترک دارد و برای config یا cache مناسب است، ولی باید thread-safe باشد.»

**۹. TransactionAttribute:**
«REQUIRED در تراکنش موجود شرکت می‌کند و اگر نبود می‌سازد. REQUIRES_NEW همیشه تراکنش جدید می‌سازد و فعلی را suspend می‌کند. MANDATORY بدون تراکنش خطا می‌دهد، SUPPORTS بدون تراکنش اجرا می‌شود و NOT_SUPPORTED تراکنش را معلق می‌کند.»

**۱۰. MDB:**
«یک Bean مصرف‌کننده JMS است که پیام‌ها را async پردازش می‌کند. وقتی استفاده می‌کنم که کلاینت نباید بلاک شود یا پردازش سنگین و قابل retry باشد. مدیریت تراکنش و ack هم توسط container انجام می‌شود.»

**۱۱. Scopeهای JSF:**
«RequestScope برای یک درخواست، ViewScope برای یک صفحه و AJAX، SessionScope برای session و ApplicationScope برای کل اپلیکیشن. ConversationScope هم برای flow چندصفحه‌ای است. انتخاب اشتباه scope باعث memory leak یا از دست رفتن state می‌شود.»

**۱۲. process و update در PrimeFaces:**
«`process` مشخص می‌کند کدام کامپوننت‌ها در درخواست AJAX decode، validate و update شوند. `update` مشخص می‌کند کدام بخش‌ها بعد از پاسخ re-render شوند. محدود کردن هر دو حجم پاسخ و هزینه render را کم می‌کند.»

**۱۳. Validator و Converter:**
«Converter بین String و Object تبدیل انجام می‌دهد، مثلاً انتخاب Entity از dropdown. Validator صحت منطقی داده را بررسی می‌کند. هر دو را با `@FacesConverter` و `@FacesValidator` پیاده‌سازی می‌کنم و پیام خطا را از MessageBundle نمایش می‌دهم.»

**۱۴. Exception Handling در JSF:**
«با ExceptionHandler سفارشی و ExceptionHandlerFactory خطاها را مدیریت می‌کنم. خطای business را به پیام کاربرپسند و خطای فنی را به log کامل تبدیل می‌کنم. صفحه error و navigation مناسب هم تعریف می‌کنم.»

**۱۵. مدرن‌سازی JSF قدیمی:**
«با Strangler pattern شروع می‌کنم: سرویس‌ها را با REST facade جدا و صفحه‌به‌صفحه به Spring Boot و React یا Vaadin مهاجرت می‌دهم. parallel run و feature flag برای کاهش ریسک استفاده می‌کنم. چالش اصلی state وابسته به View و session است.»

---

## ۲) Spring Boot

**۱. Auto-configuration:**
«با `@ConditionalOnClass` و `@ConditionalOnMissingBean` و فایل `AutoConfiguration.imports` تصمیم می‌گیرد چه Beanی بسازد. بر اساس classpath و propertyها config پیش‌فرض اعمال می‌شود و با Bean سفارشی قابل override است.»

**۲. Stereotypeها:**
«همه از `@Component` مشتق شده‌اند. `@Service` معنای لایه business، `@Repository` ترجمه exceptionهای persistence و `@Controller` لایه web را نشان می‌دهد. تفاوت عملکردی اصلی در `@Repository` است.»

**۳. `@Transactional` و self-invocation:**
«Spring با proxy تراکنش اعمال می‌کند؛ فراخوانی متد `@Transactional` از داخل همان کلاس proxy را دور می‌زند و تراکنش اعمال نمی‌شود. راه‌حل انتقال متد به Bean دیگر یا self-injection است.»

**۴. Profileها:**
«تنظیمات محیطی را در `application-{profile}.yml` نگه می‌دارم و با `@Profile` یا `spring.profiles.active` فعال می‌کنم. secretها در env یا secret manager هستند نه repo.»

**۵. Actuator:**
«سلامت، متریک، env و thread dump می‌دهد و برای مانیتورینگ عالی است. ولی باید endpointها محدود، احراز هویت‌شده و فقط در شبکه داخلی expose شوند.»

**۶. Spring Data JPA vs JPA خام:**
«Spring Data boilerplate را کم می‌کند و query derivation و pagination آماده دارد. JPA خام کنترل بیشتری می‌دهد. برای query پیچیده از `@Query` یا Native استفاده می‌کنم.»

**۷. `@ControllerAdvice`:**
«با `@ControllerAdvice` و `@ExceptionHandler` خطاها را سراسری مدیریت و به پاسخ استاندارد تبدیل می‌کنم. خطای فنی را log و خطای business را با status مناسب برمی‌گردانم.»

**۸. تست در Spring Boot:**
«`@WebMvcTest` برای لایه web، `@DataJpaTest` برای JPA، `@SpringBootTest` برای integration کامل و `@MockBean` برای جایگزینی dependency. تست‌ها را سبک و مستقل نگه می‌دارم.»

**۹. مهاجرت Java EE/Struts به Spring Boot:**
«اول modularize و جداسازی لایه‌ها، بعد REST facade، انتقال تدریجی سرویس‌ها، parallel run و در نهایت خاموش کردن legacy. تست regression و feature flag ریسک را کم می‌کند.»

**۱۰. Spring Security:**
«Filter Chain درخواست را از فیلترهای احراز هویت عبور می‌دهد. Authentication هویت و Authorization دسترسی را بررسی می‌کند. برای JWT یک فیلتر قبل از `UsernamePasswordAuthenticationFilter` اضافه می‌کنم.»

---

## ۳) Struts 1.3 / JDBC

**۱. چرخه درخواست Struts 1.3:**
«ActionServlet درخواست را به RequestProcessor می‌دهد. ActionForm پر و validate می‌شود، بعد Action اجرا و Forward یا JSP مناسب انتخاب می‌شود. همه چیز با XML config می‌شود.»

**۲. Thread Safety در Struts 1:**
«Actionها singleton هستند، پس نباید state قابل تغییر در فیلد instance نگه داشت. داده‌ها باید local یا در ActionForm و request باشند.»

**۳. اعتبارسنجی در Struts 1:**
«با متد `validate` در ActionForm یا ValidatorPlugIn و فایل XML انجام می‌شود. خطاها در ActionErrors جمع و در JSP نمایش داده می‌شوند.»

**۴. چرا Struts 1 منسوخ شد:**
«معماری monolithic، XML زیاد، تست‌پذیری ضعیف و عدم تناسب با REST و SPA باعث کنار گذاشتنش شد. مهاجرت به خاطر وابستگی ActionForm به JSP و session چالش دارد.»

**۵. مدیریت JDBC خام:**
«Connection، Statement و ResultSet را با try-with-resources می‌بندم. تراکنش را با `setAutoCommit(false)` و commit/rollback مدیریت می‌کنم. همه resourceها باید آزاد شوند.»

**۶. Connection Pool و Leak:**
«از HikariCP یا DataSource خود WebLogic استفاده می‌کنم. نشانه leak افزایش active connection و timeout است. ریشه معمولاً عدم بستن ResultSet یا Connection است.»

**۷. SQL Injection:**
«همیشه از PreparedStatement و parameter binding استفاده می‌کنم و هرگز ورودی کاربر را concatenate نمی‌کنم. برای query داینامیک هم whitelist ستون‌ها را اعمال می‌کنم.»

**۸. Batch و Pagination:**
«برای bulk از `addBatch` و `executeBatch` استفاده می‌کنم. Pagination با ROWNUM یا ROW_NUMBER و بسته به نسخه Oracle با OFFSET/FETCH انجام می‌شود.»

**۹. JDBC vs ORM:**
«JDBC برای bulk، گزارش پیچیده و SQL بهینه مناسب است. ORM برای CRUD و مدل دامنه. در پروژه واقعی معمولاً ترکیب هر دو را استفاده می‌کنم.»

---

## ۴) JasperReports

**۱. Field/Parameter/Variable:**
«Field از DataSource می‌آید، Parameter ورودی گزارش است و Variable محاسبه داخل گزارش مثل sum و count. هر کدام scope و کاربرد خودش را دارد.»

**۲. Subreport و Dataset:**
«Subreport با `JRDataSource` یا parameter به گزارش اصلی وصل می‌شود. Dataset برای query جدا و reusable است. برای گزارش پیچیده از dataset استفاده می‌کنم تا query اصلی سنگین نشود.»

**۳. گزارش حجیم:**
«Compile یک‌باره، virtualizer، streaming و aggregation در دیتابیس. از load کل داده در حافظه پرهیز می‌کنم و pagination را در query اعمال می‌کنم.»

**۴. Export و فونت فارسی:**
«Font Extension و encoding مناسب PDF تنظیم و راست‌به‌چپ و شکست حروف را تست می‌کنم. برای Excel هم نوع cell و encoding را کنترل می‌کنم.»

**۵. مهاجرت ۵ به ۷:**
«تغییر API، dependency، نسخه Java و متدهای deprecated باید بررسی شود. JRXMLها و templateها را regression test و exportها را مقایسه می‌کنم.»

**۶. DataSource گزارش:**
«از `JRBeanCollectionDataSource`، JDBC DataSource یا نتیجه JPA استفاده می‌کنم. برای داده حجیم JDBC مستقیم بهتر است چون ORM overhead دارد.»

---

## ۵) Swing / SWT / Netty

**۱. Swing vs SWT:**
«Swing lightweight و portable است و خودش widgetها را رسم می‌کند. SWT از widgetهای native سیستم استفاده می‌کند و ظاهر بومی دارد ولی وابسته به platform است.»

**۲. EDT:**
«همه updateهای UI باید در Event Dispatch Thread انجام شود. کار طولانی با SwingWorker یا thread جدا تا UI freeze نشود.»

**۳. Memory Leak در Swing/SWT:**
«Listenerهای ثبت‌شده، reference استاتیک، Timer و resourceهای native معمولاً باعث leak می‌شوند. باید listenerها remove و resourceها dispose شوند.»

**۴. dispose در SWT:**
«Widgetها و Resourceهایی مثل Font، Image و Color باید صریح dispose شوند. در غیر این صورت native leak رخ می‌دهد و اپلیکیشن کند یا کرش می‌کند.»

**۵. Threading در Netty:**
«EventLoopها threadهای I/O هستند و هر Channel به یک EventLoop اختصاص می‌یابد. ChannelPipeline زنجیره Handler است. Handler سنگین باید به Executor جدا منتقل شود تا EventLoop بلاک نشود.»

**۶. ByteBuf:**
«ByteBuf reference-counted است و باید retain/release درست انجام شود. با `SimpleChannelInboundHandler` release خودکار انجام می‌شود و leak کمتر می‌شود.»

**۷. Backpressure و Framing:**
«با `isWritable` و watermarks backpressure اعمال می‌کنم. برای framing از `LengthFieldBasedFrameDecoder` یا delimiter استفاده می‌کنم.»

**۸. Heartbeat و Reconnect:**
«با `IdleStateHandler` heartbeat می‌فرستم و در قطعی reconnect با backoff انجام می‌دهم. state کانال هم مدیریت می‌شود.»

---

## ۶) REST / SOAP / RabbitMQ

**۱. REST vs SOAP:**
«REST سبک، resource-oriented و HTTP-based است. SOAP contract-oriented با WSDL و WS-Security برای تراکنش و امنیت پیچیده. انتخاب بر اساس نیاز contract، امنیت و legacy است.»

**۲. اصول REST:**
«GET، PUT و DELETE idempotent هستند و POST نه. Statusهای مهم ۲۰۰، ۲۰۱، ۲۰۴، ۴۰۰، ۴۰۱، ۴۰۳، ۴۰۴، ۴۰۹ و ۵۰۰ هستند. طراحی باید stateless و مبتنی بر resource باشد.»

**۳. Versioning در REST:**
«URI versioning مثل `/v1` رایج‌ترین است. Header یا Media Type هم استفاده می‌شود. برای API عمومی URI خواناتر است.»

**۴. WSDL و XSD و WS-Security:**
«WSDL قرارداد سرویس و XSD ساختار داده را تعریف می‌کند. WS-Security برای امضا و رمزنگاری پیام استفاده می‌شود.»

**۵. انواع Exchange در RabbitMQ:**
«Direct مسیر دقیق، Topic بر اساس pattern، Fanout broadcast به همه queueها و Headers بر اساس header. انتخاب بر اساس نوع routing است.»

**۶. Ack/Nack/DLQ/Retry:**
«بعد از پردازش موفق ack می‌کنم. در خطا nack یا reject به DLQ می‌رود. retry با TTL و queueهای retry انجام می‌شود.»

**۷. Idempotency و ترتیب پیام:**
«کلید یکتا در consumer store نگه می‌دارم تا پیام تکراری دوباره پردازش نشود. ترتیب با single queue/consumer یا partition key حفظ می‌شود.»

**۸. Outage طراحی:**
«پیام persistent، publisher confirm، HA queue، retry، circuit breaker و Outbox pattern استفاده می‌کنم تا از دست رفتن پیام نداشته باشیم.»

---

## ۷) Vaadin / JSF PrimeFaces

**۱. Stateful server-side vs SPA:**
«Vaadin و JSF state را سمت سرور نگه می‌دارند و کلاینت سبک است. React state را سمت کلاینت دارد. Vaadin/JSF برای فرم enterprise ساده‌تر ولی memory و session سنگین‌تری دارد.»

**۲. Session و Memory:**
«view state را کم می‌کنم، داده حجیم را در session نگه نمی‌دارم و session timeout و replication تنظیم می‌کنم. در cluster هم sticky session یا replication لازم است.»

**۳. PrimeFaces AJAX vs Vaadin Push:**
«PrimeFaces AJAX برای partial update بعد از اکشن کاربر است. Push برای به‌روزرسانی real-time از سرور مناسب است.»

**۴. Scale کردن:**
«Sticky session یا session replication. در صورت امکان سرویس‌ها را stateless و session را externalize می‌کنم.»

---

## ۸) DevOps

**۱. استقرار در WebLogic:**
«WAR یا EAR را با Console یا `weblogic.Deployer` مستقر می‌کنم. DataSource و JMS با JNDI تنظیم و target روی cluster یا managed server مشخص می‌شود.»

**۲. Classloading در WebLogic:**
«پیش‌فرض parent-first است. برای کتابخانه خاص از `prefer-application-packages` استفاده می‌کنم تا نسخه اپلیکیشن اولویت داشته باشد.»

**۳. Clustering و Session Replication:**
«Cluster شامل managed serverهاست. session replication برای failover تنظیم و load balancing با proxy انجام می‌شود.»

**۴. Dockerfile چندمرحله‌ای:**
«مرحله اول با Maven build و مرحله دوم JRE runtime با copy خروجی. این کار image size را کم و build toolها را از runtime حذف می‌کند.»

**۵. Layer / Volume / Network:**
«Layerها cache می‌شوند و هر دستور یک لایه است. Volume برای persist داده و Network برای ارتباط containerها استفاده می‌شود.»

**۶. WebLogic در Docker:**
«محدودیت licensing، admin server، persistent store و portها وجود دارد. DataSource، log و session را externalize و log را به stdout می‌فرستم.»

**۷. Lifecycle و Scope در Maven:**
«Lifecycle شامل validate، compile، test، package، verify، install و deploy است. Scopeها compile، provided، runtime و test هستند. provided برای APIهایی مثل servlet است.»

**۸. Dependency Conflict:**
«با `mvn dependency:tree` تشخیص می‌دهم و با exclusion یا dependencyManagement نسخه را کنترل می‌کنم.»

**۹. GitLab CI:**
«Stageهای build، test، package، docker و deploy تعریف می‌کنم. از cache و artifacts برای سرعت و انتقال خروجی استفاده می‌کنم.»

**۱۰. Log4j2 و Log4Shell:**
«Async Appender برای performance، MDC برای correlation و RollingFile برای چرخش لاگ. Log4Shell با upgrade و غیرفعال کردن JNDI lookup رفع می‌شود.»

---

## ۹) تست

**۱. JUnit:**
«BeforeEach و AfterEach برای setup و teardown، Test برای متد تست. Unit test بدون Spring و integration با Testcontainers یا DB تست اجرا می‌شود.»

**۲. Mocking:**
«با Mockito dependencyهای خارجی را mock می‌کنم. mock بیش از حد تست را شکننده می‌کند، پس فقط مرزهای خارجی را mock می‌کنم.»

**۳. Selenium:**
«از Explicit Wait استفاده می‌کنم و Implicit Wait سراسری نمی‌گذارم. Page Object و locator پایدار مثل id یا data-test پایداری تست را بالا می‌برد.»

**۴. تست UI قدیمی:**
«برای JSF از Selenium و برای Swing از AssertJ Swing استفاده می‌کنم. مسیرهای حیاتی را اولویت می‌دهم.»

**۵. JMeter:**
«Thread Group، Sampler و Assertion تعریف می‌کنم و Throughput، Response Time و Error Rate را تحلیل می‌کنم.»

**۶. Load vs Stress:**
«Load در حد مصرف واقعی برای اطمینان از SLA. Stress فراتر از ظرفیت برای پیدا کردن نقطه شکست و رفتار سیستم.»

---

## ۱۰) Oracle / Redis

**۱. Index:**
«برای ستون‌های filter و join مفید است. DML و index زیاد overhead دارد. توابع روی ستون indexed را دور می‌زنم تا index استفاده شود.»

**۲. Execution Plan:**
«با EXPLAIN PLAN یا Autotrace بررسی می‌کنم. full table scan، cardinality و cost را تحلیل و در صورت نیاز index یا query را اصلاح می‌کنم.»

**۳. Isolation و Lock در Oracle:**
«پیش‌فرض READ COMMITTED است و lock سطح row دارد. برای تعارض از optimistic یا pessimistic استفاده می‌کنم.»

**۴. Partitioning و Sequence:**
«Range، List و Hash برای جدول حجیم استفاده می‌شود. Sequence برای تولید ID بدون contention مناسب است.»

**۵. ساختارهای Redis:**
«String، List، Set، Hash و Sorted Set. هر کدام برای cache، queue، مجموعه و ranking کاربرد دارند.»

**۶. الگوهای Cache:**
«Cache-Aside رایج‌ترین است. Write-Through برای داده حساس و TTL و eviction برای کنترل حافظه.»

**۷. هماهنگی Redis و Oracle:**
«بعد از write، cache را invalidate و TTL می‌گذارم. Redis cache است نه source of truth، پس Oracle مرجع نهایی است.»

---

## ۱۱) EclipseLink / Hibernate

**۱. تفاوت Providerها:**
«EclipseLink reference implementation JPA است. Hibernate اکوسیستم بزرگ‌تر و community بیشتری دارد. تفاوت در caching، SQL generation و extensionهاست.»

**۲. تغییر Provider:**
«ریسک queryهای native، annotationهای اختصاصی، caching و DDL وجود دارد. باید تست regression و مقایسه SQL انجام شود.»

**۳. First/Second-Level Cache:**
«First-level در Persistence Context و محدود به تراکنش است. Second-level بین sessionها مشترک است و invalidation آن باید مدیریت شود.»

**۴. Dirty Checking و Proxy:**
«Hibernate snapshot اولیه را با وضعیت فعلی مقایسه می‌کند. Proxy برای lazy loading استفاده می‌شود و باید مراقب LazyInitializationException بود.»

**۵. `@BatchSize`:**
«تعداد queryهای lazy را کاهش می‌دهد و N+1 را کم می‌کند. با join fetch هم می‌توان مشکل را حل کرد.»

**۶. Migration بین Providerها:**
«استانداردسازی JPA، حذف extensionها، تست queryها و مهاجرت تدریجی. مقایسه SQL و performance هم لازم است.»

---

## ۱۲) Jira / Markdown / PlantUML

**۱. Jira Workflow:**
«Workflow متناسب با تیم، statusهای شفاف، definition of done و sprint board تنظیم می‌کنم. گزارش و burndown هم برای شفافیت استفاده می‌شود.»

**۲. Markdown:**
«README، ADR، runbook و مستند API با Markdown می‌نویسم. در repo نگه‌داری و با code review به‌روز می‌شود.»

**۳. PlantUML:**
«Component diagram برای معماری، Sequence برای تعامل سرویس‌ها و Class برای مدل دامنه. مستندات را در repo و کنار کد نگه می‌دارم.»

---

## ۱۳) تکنولوژی‌های خودآموخته

**۱. React:**
«Hooks مثل useState و useEffect. state سمت کلاینت است برخلاف JSF و Vaadin. برای SPA و تیم frontend مناسب است.»

**۲. MongoDB:**
«Schema را embed یا reference طراحی می‌کنم. index بر اساس query pattern تعریف می‌شود.»

**۳. Neo4j:**
«Node و Relationship مدل‌سازی و Cypher برای query استفاده می‌شود. برای داده گرافی و رابطه‌محور مناسب است.»

**۴. Spring Security و JWT:**
«Authentication هویت و Authorization دسترسی را بررسی می‌کند. فیلتر JWT قبل از `UsernamePasswordAuthenticationFilter` قرار می‌گیرد.»

**۵. Kafka:**
«Partition برای parallelism و ordering. Consumer Group برای scale و offset commit برای tracking.»

**۶. Kubernetes:**
«Pod کوچک‌ترین واحد، Deployment برای replica، Service برای شبکه و ConfigMap/Secret برای تنظیمات.»

---

## ۱۴) سناریویی

**۱. طراحی SOA:**
«مرز سرویس‌ها بر اساس bounded context. Oracle source of truth، Redis cache، RabbitMQ برای async و API Gateway برای ورود. Consumerها idempotent هستند.»

**۲. مهاجرت Struts:**
«Strangler pattern، REST facade، انتقال صفحه‌به‌صفحه، parallel run و feature flag. تست regression مسیرهای حیاتی الزامی است.»

**۳. گزارش Jasper حجیم:**
«Query بهینه، aggregation در DB، virtualizer و streaming. compile یک‌باره و pagination در query.»

**۴. WebLogic در Docker:**
«Multi-stage build، DataSource و JMS خارجی، persistent volume، log به stdout و مدیریت licensing.»

**۵. باگ تولیدی سخت:**
«با log correlation، metrics، thread dump و reproduction. رفع root cause و افزودن تست و alert برای جلوگیری از تکرار.»

**۶. انتخاب ORM:**
«برای پروژه جدید Hibernate به دلیل اکوسیستم. EclipseLink اگر legacy یا نیاز خاص باشد.»

**۷. انتخاب UI:**
«JSF/PrimeFaces برای enterprise فرم‌محور، Vaadin برای توسعه سریع server-side و React برای SPA و تیم frontend.»

**۸. استراتژی تست legacy:**
«Unit برای منطق، integration برای DB، Selenium برای UI و JMeter برای performance. مسیرهای حیاتی اولویت دارند.»

**۹. Log4j2 و JMeter:**
«Log4j2 برای correlation و ردیابی، JMeter برای شبیه‌سازی بار و تحلیل bottleneck. هر دو در محیط تست استفاده می‌شوند.»

**۱۰. پیام تکراری RabbitMQ:**
«Idempotent consumer با unique key در DB یا Redis و upsert. پیام تکراری نادیده گرفته می‌شود.»

---

## ۱۵) رفتاری

**۱. سخت‌ترین چالش:**
«یک مشکل performance در اپ legacy را با profiling و لاگ پیدا کردم، رفع کردم و تست regression اضافه کردم. یاد گرفتم اندازه‌گیری قبل از بهینه‌سازی ضروری است.»

**۲. توافق برای مهاجرت:**
«با PoC و داده، ریسک و هزینه را نشان دادم و مهاجرت تدریجی پیشنهاد دادم. تیم با مسیر کم‌ریسک همراه شد.»

**۳. تصمیم اشتباه:**
«یک انتخاب فنی بدون در نظر گرفتن scale بود. با refactor اصلاح کردم و از آن به بعد checklist ارزیابی دارم.»

**۴. تعادل Deadline و کیفیت:**
«ریسک را اولویت‌بندی می‌کنم، MVP می‌دهم و مسیرهای حیاتی را تست می‌کنم. trade-off را شفاف با تیم مطرح می‌کنم.»

**۵. یادگیری تکنولوژی جدید:**
«اول با تمرین و PoC کوچک شروع می‌کنم، بعد در پروژه واقعی با ارزیابی به کار می‌برم. Kubernetes و Kafka را همین‌طور یاد گرفتم.»

---

اگر خواستی، می‌توانم این پاسخ‌ها را در قالب **PDF/چیت‌شیت تک‌صفحه‌ای** یا **فلش‌کارت پرسش-پاسخ** برای مرور سریع قبل از مصاحبه بازنویسی کنم.

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
