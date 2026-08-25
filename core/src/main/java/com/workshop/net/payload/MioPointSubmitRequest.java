package com.workshop.net.payload;

/**
 * درخواست ثبت امتیاز بازی امتیازی تحت شبکه (MioPoint) — فقط امتیاز فرستاده می‌شود؛
 * نام کاربری را سرور از روی اتصالِ لاگین‌شده تشخیص می‌دهد تا جعل ممکن نباشد.
 */
public class MioPointSubmitRequest {
    public int score;

    public MioPointSubmitRequest() {
    }

    public MioPointSubmitRequest(int score) {
        this.score = score;
    }
}
