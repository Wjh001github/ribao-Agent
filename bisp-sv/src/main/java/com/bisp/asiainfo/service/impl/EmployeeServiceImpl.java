package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.dao.EmployeePositionDao;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.asiainfo.entity.request.EmployeeRequestDto;
import com.bisp.asiainfo.entity.vo.DailyReportVO;
import com.bisp.asiainfo.entity.vo.EmployeeShowVo;
import com.bisp.asiainfo.entity.vo.EmployeeVO;
import com.bisp.asiainfo.service.DailyReportService;
import com.bisp.asiainfo.service.EmployeePositionService;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.base.core.domain.AjaxResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.bisp.asiainfo.util.PasswordUtils.md5Encrypt;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeDao, Employee> implements EmployeeService {

    @Autowired
    EmployeeDao employeeDao;
    @Autowired
    DailyReportService dailyReportService;

    @Autowired
    private EmployeePositionDao employeePositionDao;

    @Autowired
    EmployeePositionService employeePositionService;

    @Override
    public Employee getEmployeeByNtAndPws(String ntNumber,String password) {
        List<Employee> employees = employeeDao.selectList(
                new QueryWrapper<Employee>().eq("nt_number", ntNumber)
                        .eq("pwd", password)
                        .eq("status",1));
        if (employees != null && employees.size() == 1){
            return employees.get(0);
        }
        return null;
    }

    @Override
    public Employee getEmployeeByNt(String ntNumber) {
        List<Employee> employees = employeeDao.selectList(
                new QueryWrapper<Employee>().eq("nt_number", ntNumber).eq("status",1));
        if (employees != null && employees.size() == 1){
            return employees.get(0);
        }
        return null;
    }
    @Override
    public Employee getOne(QueryWrapper<Employee> queryWrapper) {
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public Boolean updateEmployee(Employee employee) {
        int updateById = employeeDao.updateById(employee);
        if (updateById > 0){
            return true;
        }else {
            return false;
        }
    }

    @Override
    public AjaxResult updateEmployee(EmployeeVO employeeVo) {
        //添加参数校验
        if (employeeVo.getNtNumber() == null || employeeVo.getNtNumber().isEmpty()){
            return AjaxResult.error("NT账号不能为空", null);
        }
        if (employeeVo.getName() == null || employeeVo.getName().isEmpty()){
            return AjaxResult.error("姓名不能为空", null);
        }
        if (employeeVo.getJobNumber() == null || employeeVo.getJobNumber().isEmpty()){
            return AjaxResult.error("工号不能为空", null);
        }
        if(employeeVo.getPostId()== null|| employeeVo.getPostId() == 0){
            return AjaxResult.error("岗位不能为空", null);
        }
        if (employeeVo.getEfficiencyLevel()== null){
            return AjaxResult.error("基础效能不能为空", null);
        }
        if (employeeVo.getReviewerId()== null){
            return AjaxResult.error("审核人不能为空", null);
        }
        Employee emp = new Employee();
        // -- 修改，要确认这个人存在才能去修改
        Employee employee = employeeDao.selectById(employeeVo.getId());
        if (employee == null){
            return AjaxResult.error("该员工不存在", null);
        }
        // -- 修改，要保证工号和nt账号是唯一的，所以需要再次校验一遍再放他们去修改
        List<Employee> jobNumber = employeeDao.selectList(new LambdaQueryWrapper<Employee>().eq(Employee::getJobNumber, employeeVo.getJobNumber()));
        if (!(jobNumber == null || jobNumber.isEmpty())){
            return AjaxResult.error("工号已经存在", null);
        }
        List<Employee> ntNumber = employeeDao.selectList(new LambdaQueryWrapper<Employee>().eq(Employee::getNtNumber, employeeVo.getNtNumber()));
        if (!(ntNumber == null || ntNumber.isEmpty())){
            return AjaxResult.error("NT账号已经存在", null);
        }
        emp.setId(employeeVo.getId());
        emp.setName(employeeVo.getName());
        emp.setJobNumber(employeeVo.getJobNumber());
        emp.setNtNumber(employeeVo.getNtNumber());
        // ---- 修改  这一段应该是修改的时候才会走进来的逻辑，所以新增的相关的逻辑不能写这块
        emp.setPostId(employeeVo.getPostId());
        emp.setReviewerId(employeeVo.getReviewerId());
        // ---- 修改  只涉及到了员工表的修改，但是添加和修改填的信息是一样的，传参里面有基础效能，所有还有可能会修改基础效能
        if (employeeVo.getEfficiencyLevel() != null){
            EmployeePosition employeePosition = new EmployeePosition();
            employeePosition.setUserId(employeeVo.getId());
            employeePosition.setEfficiencyLevel(employeeVo.getEfficiencyLevel());
            boolean b = employeePositionService.updateEmployeePosition(employeePosition);
            if (!b){
                return AjaxResult.error("修改员工基础效能失败", null);
            }
        }
        if (employeeDao.updateById(emp) > 0) {
            return AjaxResult.success("修改员工成功", null);
        }
        return AjaxResult.error("修改员工失败", null);
    }

    @Override
    @Transactional
    public AjaxResult addEmployee(EmployeeVO employeeVo) {
        // ---修改  添加一些校验 比如这个人已经添加过了
        //添加参数校验
        if (employeeVo.getNtNumber() == null || employeeVo.getNtNumber().isEmpty()){
            return AjaxResult.error("NT账号不能为空", null);
        }
        if (employeeVo.getName() == null || employeeVo.getName().isEmpty()){
            return AjaxResult.error("姓名不能为空", null);
        }
        if (employeeVo.getJobNumber() == null || employeeVo.getJobNumber().isEmpty()){
            return AjaxResult.error("工号不能为空", null);
        }
        if(employeeVo.getPostId()== null|| employeeVo.getPostId() == 0){
            return AjaxResult.error("岗位不能为空", null);
        }
        if (employeeVo.getEfficiencyLevel()== null){
            return AjaxResult.error("基础效能不能为空", null);
        }
        if (employeeVo.getReviewerId()== null){
            return AjaxResult.error("审核人不能为空", null);
        }
        List<Employee> oldList = employeeDao.selectList(new QueryWrapper<Employee>().eq("nt_Number", employeeVo.getNtNumber()));
        if (!oldList.isEmpty()){
            return AjaxResult.error("该NT已经存在", null);
        }
        List<Employee> jobNumber = employeeDao.selectList(new LambdaQueryWrapper<Employee>().eq(Employee::getJobNumber, employeeVo.getJobNumber()));
        if (!(jobNumber == null || jobNumber.isEmpty())){
            return AjaxResult.error("工号已经存在", null);
        }
        Employee employee = new Employee();
        employee.setName(employeeVo.getName());
        employee.setJobNumber(employeeVo.getJobNumber());
        employee.setNtNumber(employeeVo.getNtNumber());
        employee.setPhone(employeeVo.getPhone());
        employee.setPostId(employeeVo.getPostId());
        employee.setReviewerId(employeeVo.getReviewerId());
        //    新增默认状态为在职（1）
        employee.setStatus(1);
        if (employeeVo.getPwd()!=null){
        String pwd = employeeVo.getPwd();
        String md5Pwd = md5Encrypt(pwd);
        employee.setPwd(md5Pwd);
        }if (employeeVo.getPwd()==null){
            String pwd = employeeVo.getJobNumber();
            String md5Pwd = md5Encrypt(pwd);
            employee.setPwd(md5Pwd);
        }
        Double efficiency_level = employeeVo.getEfficiencyLevel();
        employeeDao.insert(employee);
        Long id = employee.getId();
        EmployeePosition employeePosition = new EmployeePosition();
        employeePosition.setEfficiencyLevel(efficiency_level);
        employeePosition.setPostId(employeeVo.getPostId());
        employeePosition.setUserId(id);
        employeePositionDao.insert(employeePosition);
        HashMap<String,Object> returnMap = new HashMap<>();
        returnMap.put("id", id);
        return AjaxResult.success("添加员工成功", returnMap);
    }


    @Override
    public List<HashMap<String,Object>> getLowers(String ntNumber, Date date) {
        List<HashMap<String,Object>> lowers = new ArrayList<>();
        Employee employee = getEmployeeByNt(ntNumber);
        List<Employee> employees = employeeDao.selectList
                (new QueryWrapper<Employee>()
                        .eq("reviewer_id", employee.getId())
                        .eq("status",1)
                        .apply("reviewer_id <> id"));
        for (Employee emp : employees) {
            HashMap<String,Object> lower = new HashMap<>();
            String empNt = emp.getNtNumber();
            // 把 员工信息 放到列表中
            lower.put("employee",emp);
            // 把 对应日期的填报状态也需要查出来
            List<DailyReportVO> dailyReportByDate = dailyReportService.getDailyReportByDate(empNt, date);
            if (dailyReportByDate != null && dailyReportByDate.size() > 0){
                lower.put("status",1);
            }else {
                lower.put("status",0);
            }
            lowers.add(lower);
        }
        return lowers;
    }

    @Override
    public HashMap<String,Object> getEmployeesByDeptName(EmployeeRequestDto employeeRequestDto) {
        HashMap<String,Object> result = new HashMap<>();
        PageHelper.startPage(employeeRequestDto.getPage(), employeeRequestDto.getPageSize());
//        IPage<EmployeeShowVo> employeeShowVos = new Page<>();
        List<EmployeeShowVo> employees = null;
        if (employeeRequestDto.getDeptName().equals("区域")){
            employees = employeeDao.getAllEmployee();
        }else {
            employees = employeeDao.getEmployeesByDept(employeeRequestDto.getDeptName());
        }
        PageInfo<EmployeeShowVo> employeeShowVoPageInfo = new PageInfo<>(employees);
        result.put("employeeList",employeeShowVoPageInfo.getList());
        result.put("total",employeeShowVoPageInfo.getTotal());
        return result;
    }

    @Override
    public Employee selectEmpByName(String name) {
        return employeeDao.selectByName(name);
    }

    @Override
    public List<Employee> getManager(String deptName) {
        return employeeDao.getManager(deptName);
    }

    @Override
    public AjaxResult getpostByNt(String ntNumber) {
        return AjaxResult.success(employeeDao.getpostByNt(ntNumber));
    }

    @Override
    public String getReviewerName(Long reviewerId) {
        return employeeDao.getReviewerName(reviewerId);
    }

    @Override
    public Map<String, Object> getReviewerNameAndDeptName(String reviewerId, String postId) {
        return employeeDao.getReviewerNameAndDeptName(reviewerId, postId );
    }



    @Override
    public List<HashMap<String,Object>> getAllLowers(String ntNumber, Date date) {
        Employee employee = getEmployeeByNt(ntNumber);
        Long empID = employee.getId();
        return getAllLowers(empID, date);
    }

    public List<HashMap<String,Object>> getAllLowers(Long leaderId, Date date) {
        List<HashMap<String,Object>> lowers = new ArrayList<>();
        findLowers(leaderId, lowers, date);
        return lowers;
    }

    private void findLowers(Long leaderId, List<HashMap<String,Object>> lowers,Date date) {
        List<Employee> employees = employeeDao.selectList
                (new QueryWrapper<Employee>().eq("reviewer_id", leaderId)
                        .eq("status",1)
                        .apply("reviewer_id <> id"));
        if (employees == null || employees.size() == 0){
            return;
        }
        // 查询出来的所有的下属
        for (Employee employee : employees) {
            HashMap<String,Object> lower = new HashMap<>();
            Long empId = employee.getId();
            String empNt = employee.getNtNumber();
            // 把 员工信息 放到列表中
            lower.put("employee",employee);
            // 把 对应日期的填报状态也需要查出来
            List<DailyReportVO> dailyReportByDate = dailyReportService.getDailyReportByDate(empNt, date);
            if (dailyReportByDate != null && dailyReportByDate.size() > 0){
                lower.put("status",1);
            }else {
                lower.put("status",0);
            }
            lowers.add(lower);
            if (empId.equals(leaderId)){
                return;
            }
            findLowers(empId, lowers, date);
        }

    }

}
