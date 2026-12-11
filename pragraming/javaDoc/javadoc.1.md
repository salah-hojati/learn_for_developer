    /**
     * Return a {@code Stream} that is lazily populated with {@code
     * Path} by walking the file tree rooted at a given starting file.  The
     * file tree is traversed <em>depth-first</em>, the elements in the stream
     * are {@link Path} objects that are obtained as if by {@link
     * Path#resolve(Path) resolving} the relative path against {@code start}.
     *
     * <p> This method works as if invoking it were equivalent to evaluating the
     * expression:
     * <blockquote>{@link
     * walk(Path, int, FileVisitOption...)
     * Files.walk(start, Integer.MAX_VALUE, options)
     * }</blockquote>
     * In other words, it visits all levels of the file tree.
     *
     * <p> The returned stream contains references to one or more open directories.
     * The directories are closed by closing the stream.
     *
     * @apiNote
     * This method must be used within a try-with-resources statement or similar
     * control structure to ensure that the stream's open directories are closed
     * promptly after the stream's operations have completed.
     *
     * @param   start
     *          the starting file
     * @param   options
     *          options to configure the traversal
     *
     * @return  the {@link Stream} of {@link Path}
     *
     * @throws  SecurityException
     *          If the security manager denies access to the starting file.
     *          In the case of the default provider, the {@link
     *          SecurityManager#checkRead(String) checkRead} method is invoked
     *          to check read access to the directory.
     * @throws  IOException
     *          if an I/O error is thrown when accessing the starting file.
     *
     * @see     #walk(Path, int, FileVisitOption...)
     * @since   1.8
     */
    public static Stream<Path> walk(Path start, FileVisitOption... options) throws IOException {
        return walk(start, Integer.MAX_VALUE, options);
    }
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

/**
* یک {@code Stream} برمی‌گرداند که با پیمایش درخت فایل (file tree) - که ریشه آن فایلِ آغازینِ داده‌شده است - و به صورت تنبل (lazily) با اشیاء {@code Path} پر می‌شود.
* پیمایش درخت فایل به روش «اول-عمق» (depth-first) انجام می‌شود و عناصر موجود در این جریان (stream)، اشیایی از نوع {@link Path} هستند که گویی از طریق «حل کردن» (resolving) مسیر نسبی نسبت به {@code start} (با استفاده از {@link Path#resolve(Path)}) به دست آمده‌اند.
*
* <p> عملکرد این متد به گونه‌ای است که گویی فراخوانی آن معادل ارزیابی عبارت زیر است:
* <blockquote>{@link
* walk(Path, int, FileVisitOption...)
* Files.walk(start, Integer.MAX_VALUE, options)
* }</blockquote>
* به عبارت دیگر، این متد تمام سطوح درخت فایل را پیمایش می‌کند.
*
* <p> جریان (stream) بازگردانده‌شده حاوی ارجاعاتی به یک یا چند دایرکتوری باز است. 
* با بستن این جریان، دایرکتوری‌های مذکور نیز بسته می‌شوند.
*
* @apiNote
* این متد باید درون یک دستور {@code try-with-resources} یا یک ساختار کنترلی مشابه استفاده شود تا اطمینان حاصل گردد که دایرکتوری‌های بازِ مرتبط با جریان، بلافاصله پس از پایان عملیاتِ جریان، بسته می‌شوند.
*
* @param   start
*          فایلِ آغازین (نقطه شروع پیمایش)
* @param   options
*          گزینه‌هایی برای پیکربندی نحوه پیمایش
*
* @return  یک {@link Stream} شامل اشیاء {@link Path}
*
* @throws  SecurityException
*          اگر مدیر امنیت (SecurityManager) دسترسی به فایل آغازین را رد کند. 
*          در مورد ارائه‌دهنده پیش‌فرض (default provider)، متد {@link
*          SecurityManager#checkRead(String) checkRead} فراخوانی می‌شود تا دسترسی خواندن به دایرکتوری بررسی گردد. 
* @throws  IOException
*          اگر هنگام دسترسی به فایل آغازین، خطای ورودی/خروجی (I/O error) رخ دهد. 
*
* @see     #walk(Path, int, FileVisitOption...)
* @since   1.8
  */
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
