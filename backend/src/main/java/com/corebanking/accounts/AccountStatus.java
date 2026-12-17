package com.corebanking.accounts;

public enum AccountStatus {
    ACTIVE,
    PENDING,
    DORMANT,
    FROZEN,
    LOCKED,
    CLOSED
}
// Nếu tạo tài khoản lần đầu, nó sẽ là active, nhưng tạo thêm thì là pending
// Cron job sẽ kiểm tra định kỳ, nếu hơn 6 tháng không hoạt động sẽ thành
// DORMANT.
// Chưa có nghiệp vụ xử lý DORMANT, mới chỉ để làm bài cron job
// Frozen hiện cũng chưa, do sẽ không làm phần dự khóa tài khoản mà chỉ đưa vào
// table Alert
// Locked do khách chủ động khóa tài khoản (vd sợ tài khoản đã bị breach)