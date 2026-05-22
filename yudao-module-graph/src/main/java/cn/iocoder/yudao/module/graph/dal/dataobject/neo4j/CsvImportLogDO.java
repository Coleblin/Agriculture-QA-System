package cn.iocoder.yudao.module.graph.dal.dataobject.neo4j;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.*;

import java.time.LocalDateTime;

@TableName("csv_import_log")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsvImportLogDO extends BaseDO {
    @TableId
    private Long id;
    private String fileName;
    private LocalDateTime importTime;
    private Integer recordCount;
    private Integer successCount;
    private Integer failCount;
    private String errorMsg;
    private String creator;
}