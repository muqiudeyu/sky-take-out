package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        // TODO 后期需要进行md5加密，然后再进行比对

        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    public void save(EmployeeDTO employeeDTO){
        Employee employee = new Employee();

        //对已有的属性进行复制
        BeanUtils.copyProperties(employeeDTO,employee);

        //设置账户的状态
        employee.setStatus(StatusConstant.ENABLE);

        //设置密码
        employee.setPassword(PasswordConstant.DEFAULT_PASSWORD);

        //设置创建时间和修改时间
        employee.setCreateTime(LocalDateTime.now());
        employee.setUpdateTime(LocalDateTime.now());

        //将性别设置为数字
        employee.setSex("男".equals(employeeDTO.getSex()) ? "1" : "2");

        //设置临时的创建者和被创建者的ID
        employee.setCreateUser(BaseContext.getCurrentId());
        employee.setUpdateUser(BaseContext.getCurrentId());

        //数据传输
        employeeMapper.save(employee);
    }

    public PageResult pageQuary(EmployeePageQueryDTO employeePageQueryDTO){
        PageHelper.startPage(employeePageQueryDTO.getPage(),employeePageQueryDTO.getPageSize());

        Page<Employee> page = employeeMapper.PageQuary(employeePageQueryDTO);

        long total = page.getTotal();

        List<Employee> records = page.getResult();

        return new PageResult(total,records);

    }

    public void startOrStop(Integer status,Long ID){
        Employee employee = Employee.builder()
                .status(status)
                .id(ID)
                .build();

        employeeMapper.update(employee);
    }

    public Employee getById(Integer id){
        Employee employee = employeeMapper.getById(id);
        employee.setPassword("****");
        return employee;
    }

    public void upDate(EmployeeDTO employeeDTO){
        // 1. 先查询数据库中原有的员工信息
        Employee oldEmployee = employeeMapper.getById(employeeDTO.getId().intValue());

        // 2. 直接使用老对象，只覆盖传入的新值
        Employee employee = oldEmployee;  // 直接用老对象

        // 3. 复制DTO中的非null属性到Employee（null的字段不会覆盖）
        BeanUtils.copyProperties(employeeDTO, employee);

        // 4. 设置修改时间和修改人（这两个总要更新）
        employee.setUpdateTime(LocalDateTime.now());
        employee.setUpdateUser(BaseContext.getCurrentId());
        
        employeeMapper.update(employee);
    }

    /**
     * 如果新值为null或空字符串，则使用旧值
     */
    private String getValueOrDefault(String newValue, String oldValue) {
        if (newValue == null || newValue.isEmpty()) {
            return oldValue;
        }
        return newValue;
    }

}
