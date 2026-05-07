package cn.iocoder.yudao.module.graph.service.auth;

import cn.hutool.core.util.IdUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphAuthRespVO;
import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphLoginReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphRegisterReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatMessageDO;
import cn.iocoder.yudao.module.graph.dal.dataobject.permission.GraphUserRoleDO;   // 新增
import cn.iocoder.yudao.module.graph.dal.dataobject.user.GraphUserDO;
import cn.iocoder.yudao.module.graph.dal.mysql.chat.GraphChatMessageMapper;
import cn.iocoder.yudao.module.graph.dal.mysql.permission.GraphUserRoleMapper;
import cn.iocoder.yudao.module.graph.dal.mysql.user.GraphUserMapper;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static cn.iocoder.yudao.framework.common.exception.enums.GlobalErrorCodeConstants.BAD_REQUEST;
@Service
public class GraphAuthServiceImpl implements GraphAuthService {

    @Resource
    private GraphUserMapper graphUserMapper;

    @Resource
    private GraphUserRoleMapper graphUserRoleMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private GraphChatMessageMapper graphChatMessageMapper;

    private static final Long DEFAULT_ROLE_ID = 10L;
    private static final Long TENANT_ID = 1L;
    private static final int VISITOR_CHAT_LIMIT = 3;

    // ====================== 游客登录 ======================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GraphAuthRespVO visitorLogin() {
        String username = "visitor_" + IdUtil.fastSimpleUUID().substring(0, 6);

        GraphUserDO user = new GraphUserDO();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("visitor"));
        user.setNickname("游客用户");
        user.setStatus(0);
        user.setTenantId(TENANT_ID);
        user.setDeleted(0);
        graphUserMapper.insert(user);

        GraphUserRoleDO userRole = new GraphUserRoleDO();
        userRole.setUserId(user.getId());
        userRole.setRoleId(DEFAULT_ROLE_ID);
        graphUserRoleMapper.insert(userRole);

        return GraphAuthRespVO.builder()
                .userId(user.getId())
                .token(IdUtil.fastSimpleUUID())
                .visitor(1)
                .build();
    }

// GraphAuthServiceImpl.java - 修改登录和注册方法

    // ====================== 登录 ======================
    @Override
    public GraphAuthRespVO login(GraphLoginReqVO reqVO) {
        // 使用 LambdaQueryWrapper 代替 selectOne
        GraphUserDO user = graphUserMapper.selectOne(
                new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<GraphUserDO>()
                        .eq(GraphUserDO::getUsername, reqVO.getUsername())
        );

        if (user == null) {
            throw new ServiceException(404, "账号不存在，请先注册");
        }

        if (!passwordEncoder.matches(reqVO.getPassword(), user.getPassword())) {
            throw new ServiceException(BAD_REQUEST.getCode(), "密码错误");
        }

        return GraphAuthRespVO.builder()
                .userId(user.getId())
                .token(IdUtil.fastSimpleUUID())
                .visitor(user.getUsername().startsWith("visitor_") ? 1 : 0)
                .build();
    }

    // ====================== 注册 ======================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GraphAuthRespVO register(GraphRegisterReqVO reqVO) {
        // 使用 LambdaQueryWrapper 代替 selectOne
        GraphUserDO exist = graphUserMapper.selectOne(
                new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<GraphUserDO>()
                        .eq(GraphUserDO::getUsername, reqVO.getUsername())
        );

        if (exist != null) {
            throw new ServiceException(BAD_REQUEST.getCode(), "账号已存在");
        }

        GraphUserDO user = new GraphUserDO();
        user.setUsername(reqVO.getUsername());
        user.setPassword(passwordEncoder.encode(reqVO.getPassword()));
        user.setNickname(reqVO.getNickname());
        user.setEmail(reqVO.getEmail());
        user.setStatus(0);
        user.setTenantId(TENANT_ID);
        user.setDeleted(0);
        graphUserMapper.insert(user);

        GraphUserRoleDO userRole = new GraphUserRoleDO();
        userRole.setUserId(user.getId());
        userRole.setRoleId(DEFAULT_ROLE_ID);
        userRole.setTenantId(TENANT_ID);
        graphUserRoleMapper.insert(userRole);

        return GraphAuthRespVO.builder()
                .userId(user.getId())
                .token(IdUtil.fastSimpleUUID())
                .visitor(0)
                .build();
    }
    // ====================== 游客 3 次限制 ======================
    @Override
    public void checkVisitorChatLimit(Long userId) {
        GraphUserDO user = graphUserMapper.selectById(userId);
        if (user == null) return;

        if (!user.getUsername().startsWith("visitor_")) return;

        long count = graphChatMessageMapper.selectCount(
                new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<GraphChatMessageDO>()
                        .eq(GraphChatMessageDO::getUserId, userId)
        );

        if (count >= VISITOR_CHAT_LIMIT) {
            throw new ServiceException(403, "游客体验次数已用完，请登录");
        }
    }
}