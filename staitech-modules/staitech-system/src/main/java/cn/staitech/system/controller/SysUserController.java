package cn.staitech.system.controller;

import cn.staitech.common.core.constant.UserConstants;
import cn.staitech.common.core.domain.PageResponse;
import cn.staitech.common.core.domain.R;
import cn.staitech.common.core.utils.StringUtils;
import cn.staitech.common.core.utils.poi.ExcelUtil;
import cn.staitech.common.core.web.controller.BaseController;
import cn.staitech.common.core.web.domain.AjaxResult;
import cn.staitech.common.core.web.page.TableDataInfo;
import cn.staitech.common.log.annotation.Log;
import cn.staitech.common.log.enums.BusinessType;
import cn.staitech.common.security.annotation.InnerAuth;
import cn.staitech.common.security.annotation.RequiresPermissions;
import cn.staitech.common.security.utils.SecurityUtils;
import cn.staitech.system.api.domain.*;
import cn.staitech.system.api.model.LoginUser;
import cn.staitech.system.constant.SysProjectMenuConstant;
import cn.staitech.system.constant.SysUserConstant;
import cn.staitech.system.domain.ProjectMember;
import cn.staitech.system.domain.SysOrganizationAuthorization;
import cn.staitech.system.domain.SysProjectMenu;
import cn.staitech.system.domain.SysProjectRoleMenuKey;
import cn.staitech.system.domain.user.in.*;
import cn.staitech.system.domain.user.out.OrganizationListQueryOut;
import cn.staitech.system.domain.user.out.UserQeuryOut;
import cn.staitech.system.domain.user.out.UserQueryByOut;
import cn.staitech.system.domain.user.out.data.UserInfoGetOut;
import cn.staitech.system.domain.vo.UserIdVo;
import cn.staitech.system.domain.vo.organization.OrganizationSelectResVo;
import cn.staitech.system.mapper.SysProjectMenuMapper;
import cn.staitech.system.mapper.SysProjectRoleMenuMapper;
import cn.staitech.system.service.*;
import cn.staitech.system.service.feign.SpecialRoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author staitech
 */
@Slf4j
@Api(value = "用户信息2.0", tags = "用户信息")
@RestController
@RequestMapping("/user")
public class SysUserController extends BaseController {

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysPermissionService permissionService;

    @Autowired
    private ISysConfigService configService;

    @Resource
    private SysProjectMenuMapper sysProjectMenumapper;

    @Resource
    private SysProjectRoleMenuMapper sysProjectRoleMenumapper;

    @Resource
    private SpecialRoleService specialRoleService;

    @Resource
    private ISysProjectRoleService projectRoleService;

    @Resource
    private SysOrganizationService organizationService;

    /**
     * 获取用户列详细信息
     */
    @RequiresPermissions("system:user:query")
    @GetMapping("/selectById")
    public SysUser selectById(Long userId) {
        SysUser list = userService.selectUserById(userId);
        return list;
    }

    @ApiOperation(value = "获取用户手机号列表", response = SysUser.class)
    @GetMapping("/phoneNumberList")
    public R<List<String>> phoneNumberList() {
        SysUser user = new SysUser();
        List<SysUser> list = userService.selectUsers(user);
        List<String> phoneNumberList = new ArrayList<>();
        for (SysUser users : list) {
            if (users.getPhonenumber() != null) {
                phoneNumberList.add(users.getPhonenumber());
            }
        }
        return R.ok(phoneNumberList);
    }

    @ApiOperation(value = "获取用户名称列表", response = SysUser.class)
    @GetMapping("/userNameLists")
    public R<List<String>> userNameLists() {
        SysUser user = new SysUser();
        List<SysUser> list = userService.selectUsers(user);
        List<String> userNameList = new ArrayList<>();
        for (SysUser users : list) {
            if (users.getUserName() != null) {
                userNameList.add(users.getUserName());
            }
        }
        return R.ok(userNameList);
    }


    /**
     * 获取用户列表
     */
    @ApiOperation(value = "用户列表接口（不带权限）", response = SysUser.class)
    @RequiresPermissions("system:user:query")
    @GetMapping("/userList")
    public R<List<SysUser>> list1() {
        SysUser user = new SysUser();
        List<SysUser> list = userService.selectUserList(user);

        return R.ok(list);
    }

    /**
     * 获取用户列表-只返回用户ID、用户名
     */
    @ApiOperation(value = "用户列表接口（不带权限,只返回用户ID、用户名）", response = UserIdVo.class)
    @GetMapping("/userNameList")
    public TableDataInfo userNameList(SysUser user) {
        startPage();
        List<SysUser> listUser = userService.selectUserList(user);
        List<UserIdVo> list = new ArrayList<>(listUser.size());
        for (SysUser sysUser : listUser) {
            list.add(UserIdVo.builder().userId(sysUser.getUserId()).userName(sysUser.getUserName()).build());
        }
        return getDataTable(list);
    }

    @ApiOperation(value = "用户详情数据")
    @PostMapping("/selectUserBy")
    public R<UserQueryByOut> userBy(@RequestBody SysUser user) {
        UserQueryByOut listUser = userService.selectBy(user);
        return R.ok(listUser);
    }

    @ApiOperation(value = "用户管理", response = SysUser.class)
    @Log(title = "系统管理", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:user:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysUser user) {
        List<SysUser> list = userService.selectUserList(user);
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        util.exportExcel(response, list, "用户数据");
    }

    @ApiOperation(value = "用户管理Excel导入", response = SysUser.class)
    @Log(title = "系统管理", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:user:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        List<SysUser> userList = util.importExcel(file.getInputStream());
        Long operId = SecurityUtils.getUserId();
        String message = userService.importUser(userList, updateSupport, operId);
        return AjaxResult.success(message);
    }

    @ApiOperation(value = "用户管理Excel导入", response = SysUser.class)
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        util.importTemplateExcel(response, "用户数据");
    }

    /**
     * 获取当前用户信息
     *
     * @param username
     * @return
     */
    @ApiOperation(value = "获取当前用户信息", response = LoginUser.class)
    @GetMapping("/info/{username}")
    public R<LoginUser> info(@PathVariable("username") String username) {
        SysUser sysUser = userService.selectUserByUserNameExt(username);
        if (StringUtils.isNull(sysUser)) {
            return R.fail("用户名或密码错误");
        }
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(sysUser.getUserId());
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(sysUser.getUserId());

        LoginUser loginUser = new LoginUser();
        loginUser.setSysUser(sysUser);
        loginUser.setRoles(roles);
        loginUser.setPermissions(permissions);

        /*List<SpecialRole> specialRoles = new ArrayList<>();
        List<SpecialRole> specialRoleList = specialRoleService.querySpecialRoleListByUserId(sysUser.getUserId());

        specialRoleList.forEach(s -> {
            Set permsList = new HashSet<>();
            List<SpecialRole> specialPermsList = specialRoleService.querySpecialRolePermsByRoleId(s.getRoleId());

            // 管理员拥有所有权限
            if (SysUser.isAdmin(sysUser.getUserId())) {
                permsList.add("*:*:*");
            } else {
                for (SpecialRole role : specialPermsList) {
                    permsList.add(role.getPerms());
                }
            }
            SpecialRole specialRole = SpecialRole.builder().specialId(s.getSpecialId()).roleId(s.getRoleId()).specialPermissions(permsList).build();
            specialRoles.add(specialRole);
        });
        loginUser.setSpecialRoleList(specialRoles);*/
        List<SpecialRole> special = userService.getSpecial(sysUser.getUserId());
        loginUser.setSpecialRoleList(special);
        return R.ok(loginUser);
    }

    /**
     * 注册用户信息
     */
    @ApiOperation(value = "注册用户信息", response = Boolean.class)
    @InnerAuth
    @PostMapping("/register")
    @Log(title = "系统管理", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.INSERT)
    public R<Boolean> register(@Validated @RequestBody SysUser sysUser) {
        String username = sysUser.getUserName();
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser")))) {
            return R.fail("当前系统没有开启注册功能！");
        }
        if (UserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(username))) {
            return R.fail("保存用户'" + username + "'失败，注册账号已存在");
        }
        return R.ok(userService.registerUser(sysUser));
    }

    @ApiOperation(value = "根据机构id查询详情信息")
    @InnerAuth
    @GetMapping("/selectByOrganizationId")
    public R<SysOrganizationAuthorization> selectByOrganizationId(@RequestParam(name = "organizationId", value = "organizationId", required = true) String organizationId) {
        return R.ok(organizationService.selectOrganizationAuthorizationPrimaryKey(Long.valueOf(organizationId)));

    }


    @ApiOperation(value = "根据机构id查询机构信息")
    @InnerAuth
    @GetMapping("/getOrganizationById")
    public R<OrganizationSelectResVo> getOrganizationById(@RequestParam(name = "organizationId", value = "organizationId", required = true) String organizationId) {
        return R.ok(organizationService.selectPrimaryKey(Long.valueOf(organizationId)));
    }

    /**
     * 根据用户编号获取授权角色
     */
    @ApiOperation(value = "根据用户编号获取授权角色", response = SysUser.class)
    @RequiresPermissions("system:user:query")
    @GetMapping("/authRole/{userId}")
    public AjaxResult authRole(@PathVariable("userId") Long userId) {
        AjaxResult ajax = AjaxResult.success();
        SysUser user = userService.selectUserById(userId);
        List<SysRole> roles = roleService.selectRolesByUserId(userId);
        ajax.put("user", user);
        ajax.put("roles", SysUser.isAdmin(userId) ? roles
                : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return ajax;
    }

    /**
     * 用户授权角色
     */
    @ApiOperation(value = "用户授权角色", response = AjaxResult.class)
    @RequiresPermissions("system:user:edit")
    @Log(title = "系统管理", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.GRANT)
    @PutMapping("/authRole")
    public AjaxResult insertAuthRole(Long userId, Long[] roleIds) {
        userService.checkUserDataScope(userId);
        userService.insertUserAuth(userId, roleIds);
        return success();
    }

    /**
     * 获取用户列表
     *
     * @param req
     * @return 用户列表
     */
    @ApiOperation(value = "用户列表接口-2.0", notes = "用户列表接口-wudi")
    @RequiresPermissions("system:user:query")
    @PostMapping("/list")
    public R<PageResponse<SysUser>> list(@RequestBody @Validated UserListQeuryIn req) {
        PageResponse<SysUser> resp = userService.selectUserListExt(req);
        return R.ok(resp);
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @ApiOperation(value = "获取用户信息2.0", notes = "获取登陆人的详细信息-wudi")
//    @RequiresPermissions("system:user:query")
    @GetMapping("getInfo")
    public R<UserInfoGetOut> getInfo() {
        UserInfoGetOut resp = userService.getInfo();
        return R.ok(resp);
    }

    /**
     * 根据用户编号获取详细信息
     */
    @ApiOperation(value = "根据用户编号获取详细信息:修改前查询2.0", response = UserQeuryOut.class, notes = "根据id查询用户信息-wudi")
    @RequiresPermissions("system:user:query")
    @GetMapping(value = {"/", "/{userId}"})
    public R<UserQeuryOut> getInfo(@PathVariable(value = "userId", required = false) Long userId) {

        UserQeuryOut resp = new UserQeuryOut();
        if (StringUtils.isNotNull(userId)) {
            SysUser sysUser = userService.selectUserById(userId);
            resp.setUserInfo(sysUser);
            resp.setRoleIds(sysUser.getRoleId());
        }
        return R.ok(resp);
    }

    /**
     * 新增用户
     */
    @ApiOperation(value = "用户管理：新增用户2.0", notes = "新增用户-wudi")
    @RequiresPermissions("system:user:add")
    @Log(title = "新增", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public R add(@Validated @RequestBody UserAddIn user) throws Exception {

        return userService.insertUserExt(user);


    }

    /**
     * 修改用户
     */
    @ApiOperation(value = "修改用户2.0", response = SysUser.class, notes = "修改用户-wudi")
    @RequiresPermissions("system:user:edit")
    @Log(title = "修改", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public R edit(@Validated @RequestBody UserUpdateIn req) {
        return userService.updateUserExt(req);
    }

    /**
     * 删除用户
     */
    @ApiOperation(value = "用户删除2.0", notes = "用户删除-wudi")
    @RequiresPermissions("system:user:remove")
    @Log(title = "删除", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    public R remove(@PathVariable Long[] userIds) {
        if (ArrayUtils.contains(userIds, SecurityUtils.getUserId())) {
            return R.fail("当前用户不能删除");
        }
        return R.ok(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
    @ApiOperation(value = "重置密码(修改账号密码状态)2.0", notes = "重置密码(修改账号密码状态)-wudi")
    @RequiresPermissions("system:user:edit")
    @Log(title = "重置密码", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/resetPwd")
    public R resetPwd(@RequestBody ResetPwdIn req) {
        SysUser user = new SysUser();

        user.setUserId(req.getUserId());
        userService.checkUserAllowed(user);
        if (userService.resetPwdExt(user) == 1) {
            return R.ok(SysProjectMenuConstant.INITIAL_PASSWORD);
        } else {
            return R.fail(SysProjectMenuConstant.OPERATE_ERROR);
        }
    }

    /**
     * 状态修改
     */
    @ApiOperation(value = "状态修改2.0", notes = "状态修改-wudi")
    @RequiresPermissions("system:user:status")
    @Log(title = "状态修改", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R changeStatus(@RequestBody ChangeStatusIn req) {

        return R.ok(userService.updateUserStatusExt(req));
    }

    /**
     * 修改密码
     */
    @ApiOperation(value = "修改密码2.0", notes = "密码修改-wudi")
    //@RequiresPermissions("system:user:resetpwd")
    @Log(title = "修改密码", menu = "系统管理", subMenu = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    public R updatePwd(@RequestBody @Validated PassWordUpdateIn req) {
        return userService.updatePwd(req);
    }

    @ApiOperation(value = "机构下拉框2.0", notes = "机构下拉框-wudi")
    @GetMapping("/getOrganizationList")
    public R<List<OrganizationListQueryOut>> getOrganizationList() {
        List<OrganizationListQueryOut> resp = userService.selectOrganizationList();
        return R.ok(resp);

    }
}
