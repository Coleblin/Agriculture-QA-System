package cn.iocoder.yudao.module.graph.controller.admin.neo4j.vo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "CSV导入结果响应")
public class CsvImportRespVO {
    @Schema(description = "日志ID")
    private Long logId;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "总记录数")
    private Integer recordCount;

    @Schema(description = "成功数")
    private Integer successCount;

    @Schema(description = "失败数")
    private Integer failCount;

    @Schema(description = "是否成功")
    private Boolean success;
}