package cn.iocoder.yudao.module.graph.controller.admin.neo4j.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

@Schema(description = "CSV文件上传请求")
public class CsvUploadReqVO {
    @Schema(description = "CSV文件", required = true)
    @NotBlank(message = "文件不能为空")
    private MultipartFile file;

    @Schema(description = "Neo4j节点类型", required = true, example = "User")
    @NotBlank(message = "节点类型不能为空")
    private String nodeType;

    // getter & setter
    public MultipartFile getFile() { return file; }
    public void setFile(MultipartFile file) { this.file = file; }
    public String getNodeType() { return nodeType; }
    public void setNodeType(String nodeType) { this.nodeType = nodeType; }
}