package com.bf.controller.admin;

import com.bf.annotation.AutoFill;
import com.bf.constant.JwtClaimsConstant;
import com.bf.dto.EmployeeDTO;
import com.bf.dto.EmployeeLoginDTO;
import com.bf.dto.EmployeePageQueryDTO;
import com.bf.dto.PasswordEditDTO;
import com.bf.entity.Employee;
import com.bf.enumeration.OperationType;
import com.bf.properties.JwtProperties;
import com.bf.result.PageResult;
import com.bf.result.Result;
import com.bf.service.takeout_service.EmployeeService;
import com.bf.utils.JwtUtil;
import com.bf.vo.EmployeeLoginVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
public class EmployeeController {

    @Resource
    private EmployeeService employeeService;
    @Resource
    private JwtProperties jwtProperties;

    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);
        //封装返回结果 builder构建器 EmployeeLoginVO里面需要有builder注解
        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .roles(java.util.List.of("admin"))
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * 退出
     *
     * @return
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }

    /**
     * 新增员工
     * @param
     * @return
     */
    @PostMapping
    @ApiOperation("新增员工")
    @AutoFill(value = OperationType.INSERT)
    public Result save(@RequestBody EmployeeDTO employeeDTO)
    {
        log.info("新增员工：{}",employeeDTO);
        employeeService.save(employeeDTO);
        return Result.success();
    }
    /**
     * 员工分页查询
     * @param page
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("员工分页查询")
    public Result<PageResult> page(EmployeePageQueryDTO  page)
    {
        PageResult pageResult = employeeService.pageQuery(page);
        log.info("员工分页查询：{}",pageResult);
        return Result.success(pageResult);
    }

    /**
     * 启用禁用员工账号
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("启用禁用员工账号")
    public Result startorstop(@PathVariable Integer status, Long id)
    {
        log.info("员工状态：{}",status);
        employeeService.startorstop(status,id);
        return Result.success() ;
    }
    /**
     * 编辑员工信息 数据回显
     * @param  id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("编辑员工信息 数据回显")
    public Result<Employee> getById(@PathVariable Long id)
    {
        log.info("员工id：{}",id);
        Employee employee = employeeService.getById(id);
        return Result.success(employee);
    }
    /**
     * 编辑员工信息
     * @param employeeDTO
     * @return
     */
    @PutMapping
    @ApiOperation("编辑员工信息")
    @AutoFill(value = OperationType.UPDATE)
    public Result update(@RequestBody EmployeeDTO employeeDTO)
    {
        log.info("员工信息：{}",employeeDTO);
        employeeService.update(employeeDTO);
        return Result.success();
    }
    /**
     * 修改密码
     * @param passwordEditDTO
     * @return
     */
    @PutMapping("/editPassword")
    @ApiOperation("修改密码")
    public Result updatePassword(@RequestBody PasswordEditDTO passwordEditDTO)
    {
        log.info("修改密码：{}",passwordEditDTO);
        employeeService.updatePassword(passwordEditDTO);
        return Result.success();
    }

}
