package com.corebanking.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.corebanking.accounts.AccountController;
import com.corebanking.accounts.AccountService;
import com.corebanking.accounts.AccountStatus;
import com.corebanking.accounts.AccountTier;
import com.corebanking.accounts.dtos.AccountResponse;
import com.corebanking.analysis.AnalysisController;
import com.corebanking.analysis.AnalysisService;
import com.corebanking.analysis.dtos.TransactionAnalysisResponse;
import com.corebanking.auth.AuthController;
import com.corebanking.auth.AuthService;
import com.corebanking.auth.CustomUserDetailsService;
import com.corebanking.auth.JwtService;
import com.corebanking.auth.dtos.AuthResponse;
import com.corebanking.basicstatistics.BasicStatisticController;
import com.corebanking.basicstatistics.BasicStatisticService;
import com.corebanking.customers.CustomerController;
import com.corebanking.customers.CustomerService;
import com.corebanking.customers.CustomerType;
import com.corebanking.customers.dtos.CustomerResponse;
import com.corebanking.fileexport.ExportFormat;
import com.corebanking.fileexport.FileExportController;
import com.corebanking.fileexport.FileExportJobResponse;
import com.corebanking.fileexport.FileExportJobService;
import com.corebanking.fileexport.FileExportService;
import com.corebanking.fileexport.exporter.StatementExporter;
import com.corebanking.security.AlertController;
import com.corebanking.security.AlertService;
import com.corebanking.security.AlertStatus;
import com.corebanking.security.dtos.AlertResponse;
import com.corebanking.transactions.TransactionController;
import com.corebanking.transactions.TransactionService;
import com.corebanking.transactions.TransactionStatus;
import com.corebanking.transactions.TransactionType;
import com.corebanking.transactions.dtos.TransactionResponse;
import com.corebanking.users.UserController;
import com.corebanking.users.UserRole;
import com.corebanking.users.UserService;
import com.corebanking.users.UserStatus;
import com.corebanking.users.dtos.UserResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
        AuthController.class,
        UserController.class,
        CustomerController.class,
        AccountController.class,
        TransactionController.class,
        AnalysisController.class,
        FileExportController.class,
        BasicStatisticController.class,
        AlertController.class
})
@Import(MockMvcSecurityTestConfig.class)
class CoreBankingControllerMockMvcTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean private AuthService authService;
    @MockBean private JwtService jwtService;
    @MockBean private CustomUserDetailsService customUserDetailsService;
    @MockBean private UserService userService;
    @MockBean private CustomerService customerService;
    @MockBean private AccountService accountService;
    @MockBean private TransactionService transactionService;
    @MockBean private AnalysisService analysisService;
    @MockBean private FileExportService fileExportService;
    @MockBean private FileExportJobService fileExportJobService;
    @MockBean(name = "excelStatementExporter") private StatementExporter excelStatementExporter;
    @MockBean(name = "pdfStatementExporter") private StatementExporter pdfStatementExporter;
    @MockBean private BasicStatisticService basicStatisticService;
    @MockBean private AlertService alertService;

    @Test
    void authRegister_shouldReturnCreatedForValidBody() throws Exception {
        when(authService.register(any())).thenReturn(AuthResponse.builder()
                .accessToken("token")
                .tokenType("Bearer")
                .userId(1L)
                .username("customer01")
                .role("CUSTOMER")
                .build());

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"customer01","password":"Password123!","customerId":8}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("customer01"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void authLogin_shouldRejectInvalidBody() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"","password":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void usersBulk_shouldAllowStaffAndExposePageResponse() throws Exception {
        when(userService.getBulk(any())).thenReturn(new PageImpl<>(List.of(
                UserResponse.builder().id(1L).username("staff").role(UserRole.STAFF)
                        .status(UserStatus.ACTIVE).build())));

        mockMvc.perform(get("/api/v1/users?page=0&size=10&sort=username,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("staff"));
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    void usersBulk_shouldRejectCustomer() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    void customerMe_shouldAllowAuthenticatedCustomer() throws Exception {
        when(customerService.getCurrentCustomer(any())).thenReturn(CustomerResponse.builder()
                .id(8L).name("Nguyen Van A").email("a@example.com")
                .customerType(CustomerType.PERSONAL).build());

        mockMvc.perform(get("/api/v1/customers/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.name").value("Nguyen Van A"));
    }

    @Test
    void customerMe_shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/v1/customers/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void accountCreate_shouldReturnCreated() throws Exception {
        when(accountService.create(any())).thenReturn(AccountResponse.builder()
                .id(3L).customerId(8L).balance(new BigDecimal("1000000"))
                .transactionLimit(new BigDecimal("50000000"))
                .status(AccountStatus.ACTIVE).tier(AccountTier.BASIC).build());

        mockMvc.perform(post("/api/v1/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":8,"balance":1000000,"transactionLimit":50000000}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void accountDelete_shouldRejectStaff() throws Exception {
        mockMvc.perform(delete("/api/v1/accounts/3").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    void transactionDeposit_shouldAllowAuthenticatedCustomer() throws Exception {
        when(transactionService.deposit(any(), any())).thenReturn(TransactionResponse.builder()
                .id(42L).transactionType(TransactionType.DEPOSIT)
                .amount(new BigDecimal("100000"))
                .status(TransactionStatus.SUCCESS)
                .transactionFee(BigDecimal.ZERO)
                .transactionTime(Instant.parse("2026-12-01T00:00:00Z"))
                .build());

        mockMvc.perform(post("/api/v1/transactions/me/deposit")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idempotencyKey":"deposit-001","accountId":3,"amount":100000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    void transactionBulk_shouldRejectCustomer() throws Exception {
        mockMvc.perform(get("/api/v1/transactions"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void weeklyAnalysis_shouldBindDateParameters() throws Exception {
        when(analysisService.getWeeklyAnalysis(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31)))
                .thenReturn(List.of(TransactionAnalysisResponse.builder()
                        .periodStart(LocalDate.of(2026, 11, 30))
                        .periodEnd(LocalDate.of(2026, 12, 6))
                        .totalVolume(new BigDecimal("100000"))
                        .build()));

        mockMvc.perform(get("/api/v1/analysis/transactions/weekly")
                        .param("fromDate", "2026-12-01")
                        .param("toDate", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].totalVolume").value(100000));
    }

    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void fileExportAsync_shouldReturnCreatedJob() throws Exception {
        when(fileExportJobService.createJob(any(), any(), any(), any(), any()))
                .thenReturn(FileExportJobResponse.builder()
                        .accountId(3L).format(ExportFormat.EXCEL)
                        .status(com.corebanking.fileexport.FileExportJobStatus.PENDING)
                        .build());

        mockMvc.perform(post("/api/v1/file-exports/statements/async")
                        .with(csrf())
                        .param("accountId", "3")
                        .param("fromDate", "2026-12-01")
                        .param("toDate", "2026-12-31")
                        .param("format", "EXCEL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(3))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    void basicStatistics_shouldRejectCustomer() throws Exception {
        mockMvc.perform(get("/api/v1/basic-statistics/customers-by-location"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void alerts_shouldPassFiltersToService() throws Exception {
        when(alertService.getAlerts(any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(AlertResponse.builder()
                        .id(1L).transactionId(42L).reason("LARGE_TRANSACTION")
                        .status(AlertStatus.PENDING).build())));

        mockMvc.perform(get("/api/v1/alerts")
                        .param("accountId", "3")
                        .param("status", "PENDING")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].transactionId").value(42))
                .andExpect(jsonPath("$.content[0].status").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "customer", roles = "CUSTOMER")
    void alerts_shouldRejectCustomer() throws Exception {
        mockMvc.perform(get("/api/v1/alerts"))
                .andExpect(status().isForbidden());
    }
}
