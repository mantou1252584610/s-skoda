package com.eskoda.sdkv3;

import com.alibaba.fastjson.JSON;
import com.eskoda.common.EsignSdkV3Client;
import com.timevale.esign.paas.tech.bean.result.AccountInfoResult;
import com.timevale.esign.paas.tech.service.AccountService;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * v2 重复 fp_seal 数据清理：按 id_no 分组，调用 e签宝3.0 SDK 校验 accountId 是否仍存在，
 * 在 e签宝有效的记录中保留 gmt_create 最新的一条，其余同 id_no 记录生成失效 SQL。
 *
 * <p>运行示例（默认只生成 SQL，不执行数据库）：
 * <pre>
 * mvn -pl v3 test -Dtest=V2SealDuplicateCleanupTest#cleanupV2DuplicateSeals \
 *   -Dseal.cleanup.input=/Users/mantou/Downloads/v2版本的数据.xls \
 *   -Dseal.cleanup.output.dir=/Users/mantou/Downloads
 * </pre>
 *
 * <p>可选参数：
 * <ul>
 *   <li>seal.cleanup.input - 输入 xls 路径</li>
 *   <li>seal.cleanup.output.dir - 输出目录，默认与输入文件同目录</li>
 *   <li>seal.cleanup.sleep.ms - 每次调 e签宝间隔毫秒，默认 200</li>
 * </ul>
 */
public class V2SealDuplicateCleanupTest {

    private static final String DEFAULT_INPUT = System.getProperty("user.home") + "/Downloads/v2版本的数据.xls";
    private static final DataFormatter DATA_FORMATTER = new DataFormatter();

    private static AccountService accountService;

    @BeforeClass
    public static void init() {
        accountService = EsignSdkV3Client.getServiceClient().accountService();
    }

    @Test
    public void cleanupV2DuplicateSeals() throws Exception {
        String inputPath = System.getProperty("seal.cleanup.input", DEFAULT_INPUT);
        File inputFile = new File(inputPath);
        if (!inputFile.exists()) {
            throw new IllegalStateException("输入文件不存在: " + inputFile.getAbsolutePath());
        }
        String outputDir = System.getProperty("seal.cleanup.output.dir", inputFile.getParent());
        long sleepMs = Long.parseLong(System.getProperty("seal.cleanup.sleep.ms", "200"));

        List<SealRow> rows = readExcel(inputFile);
        Map<String, List<SealRow>> byIdNo = groupByIdNo(rows);

        Map<String, Boolean> accountExistsCache = new HashMap<String, Boolean>();
        Map<String, String> accountQueryMsgCache = new HashMap<String, String>();

        List<SealDecision> decisions = new ArrayList<SealDecision>();
        int noValidAccountGroups = 0;

        for (Map.Entry<String, List<SealRow>> entry : byIdNo.entrySet()) {
            String idNo = entry.getKey();
            List<SealRow> group = entry.getValue();
            group.sort(latestFirstComparator());

            List<SealRow> esignValidRows = new ArrayList<SealRow>();
            for (SealRow row : group) {
                if (isEsignAccountValid(row.getAccountId(), accountExistsCache, accountQueryMsgCache, sleepMs)) {
                    esignValidRows.add(row);
                }
            }

            SealRow keepRow = null;
            if (!esignValidRows.isEmpty()) {
                esignValidRows.sort(latestFirstComparator());
                keepRow = esignValidRows.get(0);
            } else {
                noValidAccountGroups++;
            }

            for (SealRow row : group) {
                boolean keep = keepRow != null && keepRow.getSealId().equals(row.getSealId());
                String reason;
                if (keep) {
                    reason = "KEEP_ESIGN_VALID_LATEST_CREATE";
                } else if (keepRow == null) {
                    reason = "INVALIDATE_NO_VALID_ESIGN_ACCOUNT";
                } else if (!Boolean.TRUE.equals(accountExistsCache.get(row.getAccountId()))) {
                    reason = "INVALIDATE_ESIGN_ACCOUNT_NOT_FOUND";
                } else {
                    reason = "INVALIDATE_DUPLICATE_OLDER";
                }
                decisions.add(new SealDecision(idNo, row, keep, reason, accountQueryMsgCache.get(row.getAccountId())));
            }
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File sqlFile = new File(outputDir, "v2_seal_cleanup_" + timestamp + ".sql");
        File reportFile = new File(outputDir, "v2_seal_cleanup_report_" + timestamp + ".csv");
        writeSql(decisions, sqlFile);
        writeReport(decisions, reportFile);

        long keepCount = 0;
        long invalidateCount = 0;
        for (SealDecision decision : decisions) {
            if (decision.keep) {
                keepCount++;
            } else {
                invalidateCount++;
            }
        }

        System.out.println("========== v2 seal 清理结果 ==========");
        System.out.println("输入文件: " + inputFile.getAbsolutePath());
        System.out.println("id_no 企业数: " + byIdNo.size());
        System.out.println("总记录数: " + rows.size());
        System.out.println("保留: " + keepCount);
        System.out.println("待失效: " + invalidateCount);
        System.out.println("无任何有效 e签宝账号的 id_no 组: " + noValidAccountGroups);
        System.out.println("SQL 文件: " + sqlFile.getAbsolutePath());
        System.out.println("报告文件: " + reportFile.getAbsolutePath());
        System.out.println("======================================");
    }

    private static boolean isEsignAccountValid(String accountId,
                                               Map<String, Boolean> cache,
                                               Map<String, String> msgCache,
                                               long sleepMs) throws InterruptedException {
        if (accountId == null || accountId.trim().isEmpty()) {
            return false;
        }
        String key = accountId.trim().toUpperCase();
        if (cache.containsKey(key)) {
            return cache.get(key);
        }
        AccountInfoResult result = accountService.getAccountInfo(key, false);
        String resultJson = JSON.toJSONString(result);
        boolean valid = result != null
                && result.getErrCode() == 0
                && result.getAccountId() != null
                && !result.getAccountId().trim().isEmpty();
        cache.put(key, valid);
        msgCache.put(key, resultJson);
        System.out.println((valid ? "[有效]" : "[无效]") + " accountId=" + key + " => errCode="
                + (result == null ? "null" : result.getErrCode()));
        if (sleepMs > 0) {
            Thread.sleep(sleepMs);
        }
        return valid;
    }

    private static List<SealRow> readExcel(File file) throws Exception {
        List<SealRow> rows = new ArrayList<SealRow>();
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new HSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(0);
            Map<String, Integer> colIndex = new HashMap<String, Integer>();
            for (int i = 0; i < header.getLastCellNum(); i++) {
                colIndex.put(DATA_FORMATTER.formatCellValue(header.getCell(i)).trim(), i);
            }
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                SealRow sealRow = new SealRow();
                sealRow.setIdNo(cell(row, colIndex, "id_no"));
                sealRow.setSealId(cell(row, colIndex, "seal_id"));
                sealRow.setAccountId(cell(row, colIndex, "account_id"));
                sealRow.setAuthVersion(parseInt(cell(row, colIndex, "auth_version")));
                sealRow.setStatus(parseInt(cell(row, colIndex, "status")));
                sealRow.setName(cell(row, colIndex, "name"));
                sealRow.setGmtCreate(parseExcelDate(row.getCell(colIndex.get("gmt_create"))));
                sealRow.setGmtModified(parseExcelDate(row.getCell(colIndex.get("gmt_modified"))));
                rows.add(sealRow);
            }
        }
        return rows;
    }

    private static String cell(Row row, Map<String, Integer> colIndex, String name) {
        Integer idx = colIndex.get(name);
        if (idx == null) {
            return "";
        }
        return DATA_FORMATTER.formatCellValue(row.getCell(idx)).trim();
    }

    private static int parseInt(String value) {
        if (value == null || value.isEmpty()) {
            return 0;
        }
        return (int) Double.parseDouble(value);
    }

    private static double parseExcelDate(Cell cell) {
        if (cell == null) {
            return 0D;
        }
        try {
            if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                Date date = cell.getDateCellValue();
                return date == null ? 0D : date.getTime();
            }
        } catch (Exception ignored) {
            // fall through
        }
        String text = DATA_FORMATTER.formatCellValue(cell).trim();
        if (text.isEmpty()) {
            return 0D;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0D;
        }
    }

    private static Comparator<SealRow> latestFirstComparator() {
        return Comparator.comparing(SealRow::getGmtCreate).reversed()
                .thenComparing(row -> parseSealId(row.getSealId()), Comparator.reverseOrder());
    }

    private static long parseSealId(String sealId) {
        try {
            return Long.parseLong(sealId);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private static Map<String, List<SealRow>> groupByIdNo(List<SealRow> rows) {
        Map<String, List<SealRow>> map = new TreeMap<String, List<SealRow>>();
        for (SealRow row : rows) {
            String idNo = row.getIdNo();
            if (!map.containsKey(idNo)) {
                map.put(idNo, new ArrayList<SealRow>());
            }
            map.get(idNo).add(row);
        }
        return map;
    }

    private static void writeSql(List<SealDecision> decisions, File sqlFile) throws Exception {
        List<Long> invalidateSealIds = new ArrayList<Long>();
        for (SealDecision decision : decisions) {
            if (!decision.keep) {
                invalidateSealIds.add(Long.parseLong(decision.row.getSealId()));
            }
        }

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(sqlFile), StandardCharsets.UTF_8))) {
            writer.println("-- v2 重复 fp_seal 清理 SQL");
            writer.println("-- 生成时间: " + new Date());
            writer.println("-- 逻辑: 同 id_no 在 e签宝仍有效的 account 中保留 gmt_create 最新一条，其余 status=0");
            writer.println();
            writer.println("START TRANSACTION;");
            writer.println();

            if (!invalidateSealIds.isEmpty()) {
                writer.println("-- Step 1: 失效重复/无效 fp_seal");
                writer.println("UPDATE fp_seal");
                writer.println("SET status = 0, gmt_modified = NOW()");
                writer.println("WHERE status = 1");
                writer.println("  AND seal_id IN (");
                for (int i = 0; i < invalidateSealIds.size(); i++) {
                    writer.print("    " + invalidateSealIds.get(i));
                    writer.println(i == invalidateSealIds.size() - 1 ? "" : ",");
                }
                writer.println("  );");
                writer.println();

                writer.println("-- Step 2: 同步失效 fp_user_seal_ref");
                writer.println("UPDATE fp_user_seal_ref");
                writer.println("SET status = 0, gmt_modified = NOW()");
                writer.println("WHERE status = 1");
                writer.println("  AND seal_id IN (");
                for (int i = 0; i < invalidateSealIds.size(); i++) {
                    writer.print("    " + invalidateSealIds.get(i));
                    writer.println(i == invalidateSealIds.size() - 1 ? "" : ",");
                }
                writer.println("  );");
            } else {
                writer.println("-- 无需失效记录");
            }

            writer.println();
            writer.println("-- 执行后核对: 每个 id_no 应仅剩 1 条 status=1 的 v2 记录（或无有效 e签宝账号则全部为 0）");
            writer.println("COMMIT;");
        }
    }

    private static void writeReport(List<SealDecision> decisions, File reportFile) throws Exception {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(reportFile), StandardCharsets.UTF_8))) {
            writer.println("id_no,seal_id,account_id,name,auth_version,action,reason,esign_query_result");
            for (SealDecision decision : decisions) {
                SealRow row = decision.row;
                writer.printf("%s,%s,%s,%s,%s,%s,%s,%s%n",
                        csv(row.getIdNo()),
                        csv(row.getSealId()),
                        csv(row.getAccountId()),
                        csv(row.getName()),
                        row.getAuthVersion(),
                        decision.keep ? "KEEP" : "INVALIDATE",
                        csv(decision.reason),
                        csv(decision.esignMsg));
            }
        }
    }

    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private static class SealRow {
        private String idNo;
        private String sealId;
        private String accountId;
        private int authVersion;
        private int status;
        private String name;
        private double gmtCreate;
        private double gmtModified;

        public String getIdNo() {
            return idNo;
        }

        public void setIdNo(String idNo) {
            this.idNo = idNo;
        }

        public String getSealId() {
            return sealId;
        }

        public void setSealId(String sealId) {
            this.sealId = sealId;
        }

        public String getAccountId() {
            return accountId;
        }

        public void setAccountId(String accountId) {
            this.accountId = accountId;
        }

        public int getAuthVersion() {
            return authVersion;
        }

        public void setAuthVersion(int authVersion) {
            this.authVersion = authVersion;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public double getGmtCreate() {
            return gmtCreate;
        }

        public void setGmtCreate(double gmtCreate) {
            this.gmtCreate = gmtCreate;
        }

        public double getGmtModified() {
            return gmtModified;
        }

        public void setGmtModified(double gmtModified) {
            this.gmtModified = gmtModified;
        }
    }

    private static class SealDecision {
        private final String idNo;
        private final SealRow row;
        private final boolean keep;
        private final String reason;
        private final String esignMsg;

        private SealDecision(String idNo, SealRow row, boolean keep, String reason, String esignMsg) {
            this.idNo = idNo;
            this.row = row;
            this.keep = keep;
            this.reason = reason;
            this.esignMsg = esignMsg;
        }
    }
}
