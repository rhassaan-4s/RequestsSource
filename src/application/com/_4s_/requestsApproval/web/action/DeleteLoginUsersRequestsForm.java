package com._4s_.requestsApproval.web.action;

import java.beans.PropertyEditorSupport;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import com._4s_.common.model.Employee;
import com._4s_.common.model.Settings;
import com._4s_.common.util.MultiCalendarDate;
import com._4s_.common.web.action.BaseSimpleFormController;
import com._4s_.requestsApproval.model.LoginUsers;
import com._4s_.requestsApproval.model.LoginUsersRequests;
import com._4s_.requestsApproval.model.RequestTypes;
import com._4s_.requestsApproval.service.RequestsApprovalManager;

@Controller
@RequestMapping("/deleteLoginUsersRequestsForm.html")
public class DeleteLoginUsersRequestsForm extends BaseSimpleFormController{
	@Autowired
	private RequestsApprovalManager requestsApprovalManager;

	public RequestsApprovalManager getRequestsApprovalManager() {
		return requestsApprovalManager;
	}

	public void setRequestsApprovalManager(
			RequestsApprovalManager requestsApprovalManager) {
		this.requestsApprovalManager = requestsApprovalManager;
	}
	
	@InitBinder("loginUsersRequests")
	protected void initLoginUsersRequestsBinder(WebDataBinder binder) {

		binder.registerCustomEditor(RequestTypes.class, "request_id", new PropertyEditorSupport() {

			@Override
			public void setAsText(String text) {
				if (text == null || text.trim().isEmpty()) {
					setValue(null);
					return;
				}

				Long id = Long.valueOf(text.trim());

				RequestTypes requestType = (RequestTypes) requestsApprovalManager
						.getObjectByParameter(RequestTypes.class, "id", id);

				setValue(requestType);
			}
		});
	}
	
	@RequestMapping(method = RequestMethod.GET)  
	public String initForm(ModelMap model,HttpServletRequest request){
		log.debug(">>>>>>>>>>>>>>>>>>>>>>>>>>>> Start formBackingObject: >>>>>>>>>>>>>>>>>>>>>>>>>>>");

		LoginUsersRequests loginUsersRequests=new LoginUsersRequests();
		
		log.debug(">>>>>>>>>>>>>>>>>>>>>>>>>>>> End formBackingObject: >>>>>>>>>>>>>>>>>>>>>>>>>>>");
		model.addAttribute(loginUsersRequests);
		return "deleteLoginUsersRequestsForm";
	}
	
	//**************************************** referenceData ***********************************************\\
	@ModelAttribute("model")	
	public Map populateWebFrameworkList(@RequestParam(value = "error", required = false) String error,
			@ModelAttribute LoginUsersRequests command,HttpServletRequest request) 
	{
		log.debug(">>>>>>>>>>>>>>>>>>>>>>> Starting referenceData: >>>>>>>>>>>>>>>>>>>>>>>>>>>");

		String pageString = request.getParameter("page");
		int pageNumber;
		if (pageString != null && !pageString.equals("")){
			pageNumber = new Long(pageString).intValue();
		}   
		else{
			pageNumber = 0;
		}
		
		
		List<String> order =new ArrayList<String>();
		order.add("empCode");
		order.add("period_from");
		
		Date fromDate = null;
		Date toDate = null;
		Long requestTypeId = null;
		String empCode = null;
		
		String requestNumberStr = null;
		
		LoginUsersRequests loginUsersRequests=(LoginUsersRequests) command;
		Map model=new HashMap();		
		
		Employee emp =(Employee) request.getSession().getAttribute("employee");
		log.debug("---ref-emp from session---"+request.getSession().getAttribute("employee"));
		
		
//		String emp_code = request.getParameter("empCode");
//		log.debug("----emp_code---"+emp_code);
		
		String requestNumber = request.getParameter("requestNumber");
		if(requestNumber!=null && !requestNumber.equals("")){
			requestNumberStr = requestNumber;
//			List loginUserReqs=(List) requestsApprovalManager.getObjectsByParameterOrderedByFieldList(LoginUsersRequests.class, "requestNumber", requestNumber, order);
//			model.put("loginUserReqs", loginUserReqs);
		}
		String requestType= request.getParameter("requestType");
		log.debug("--requestType--"+requestType);
		
		if(requestType!=null && !requestType.equals("")){
//			List loginUserReqs=(List) requestsApprovalManager.getObjectsByParameterOrderedByFieldList(LoginUsersRequests.class, "request_id.id", new Long(requestType), order);
//			log.debug("--loginUserReqs--"+loginUserReqs.size());
//			model.put("loginUserReqs", loginUserReqs);
			requestTypeId = new Long(requestType);
		}
		if(emp.getEmpCode()!=null && !emp.getEmpCode().equals("")){
//			log.debug("---xxxxxxxCodeName--");
//			LoginUsers loginUser=(LoginUsers) requestsApprovalManager.getObjectByParameter(LoginUsers.class, "empCode", emp);
//
//			log.debug("--loginUser.getName()--"+loginUser.getName());
//			List loginUserReqs=(List) requestsApprovalManager.getObjectsByParameterOrderedByFieldList(LoginUsersRequests.class, "login_user", loginUser, order);
//			
//			if(requestType!=null && !requestType.equals("")){
//				loginUserReqs=(List) requestsApprovalManager.getObjectsByTwoParametersOrderedByFieldList(LoginUsersRequests.class, "request_id.id", new Long(requestType), "empCode",emp.getEmpCode(),order);
//				log.debug("--loginUserReqs--"+loginUserReqs.size());
//						
//			}
//			model.put("loginUserReqs", loginUserReqs);
			empCode = emp.getEmpCode();
		}

		String dateFrom = request.getParameter("dateFrom");
		log.debug("--dateFrom--"+dateFrom);
		
		String dateTo = request.getParameter("dateTo");
		log.debug("--dateTo--"+dateTo);
		
		log.debug("---xxxxxxxDatePeriod--");		
		
		MultiCalendarDate mCalDate = new MultiCalendarDate();
		
		
		if (dateFrom != null && dateTo != null ){
			log.debug("-00000000000---");
			if (!dateFrom.equals("") && !dateTo.equals("") ) {
					
				log.debug(">>>>>>>>>>>Valid date format");
				log.debug(">>>>>>>>>>>>>fromDateString "+ dateFrom);
				//fromDateStr = fromDateString +" 00:00";
				mCalDate.setDateTimeString(dateFrom,new Boolean(true));
				fromDate = mCalDate.getDate();
				log.debug(">>>>>>>>>>>>>fromDate "+ fromDate);
				log.debug(">>>>>>>>>>>>>toDateString "+ dateTo);
				//toDateStr = toDateString+ " 23:59";
				mCalDate.setDateTimeString(dateTo,new Boolean(false));
				toDate= mCalDate.getDate();
				log.debug(">>>>>>>>>>>>>toDate "+ toDate);
	
				
				List loginUserReqs= new ArrayList();
				
				if(requestType!=null && !requestType.equals("")){
					requestTypeId = new Long(requestType);
				}
				if(emp.getEmpCode()!=null && !emp.getEmpCode().equals("")){
					empCode = emp.getEmpCode();
				}
//				loginUserReqs=(List) requestsApprovalManager.getRequestsByDatePeriodAndRequestTypeAndEmpCode(fromDate, toDate, requestTypeId, empCode);
//				model.put("loginUserReqs", loginUserReqs);
			}
		}
		
		model = requestsApprovalManager.getPagedRequestsByDatePeriodAndRequestTypeForEmployee(fromDate, toDate, requestTypeId, requestNumber, empCode, pageNumber, 40);
		
//		if( requestNumber!=null && dateFrom!=null && dateTo!=null && requestType!=null){
//			if(( requestNumber.equals(""))&&(dateFrom.equals(""))&&(dateTo.equals(""))&&(requestType.equals(""))){
//				List allRequests=requestsApprovalManager.getObjectsByParameter(LoginUsersRequests.class,"empCode",emp.getEmpCode());
//				model.put("loginUserReqs", allRequests);
//			}
//		}
		
		model.put("requestTypeList", requestsApprovalManager.getObjects(RequestTypes.class));
		model.put("requestNumber", requestNumberStr);
		model.put("empCode", emp.getEmpCode());
		model.put("requestType", requestType);
		model.put("dateFrom", dateFrom);
		model.put("dateTo", dateTo);
		
		String requestId=request.getParameter("requestId");
		log.debug("----requestId----"+requestId);
		if(requestId!=null && !requestId.equals("")){
			loginUsersRequests=(LoginUsersRequests) requestsApprovalManager.getObjectByParameter(LoginUsersRequests.class, "id", Long.parseLong(requestId));
			if(loginUsersRequests!=null && !loginUsersRequests.equals("")){
				if(loginUsersRequests.getApproved()==0){
		//			log.debug("--el sha5s ele el id bta3o da---"+requestsApprovalManager.getObjectByParameter(LoginUsersRequests.class, "id", new Long(requestId)));
					requestsApprovalManager.removeObject(loginUsersRequests);
				}
				else if (loginUsersRequests.getApproved()==1){
//					errors.reject("requestsApproval.errors.requestToBeDeletedIsAlreadyApproved");
					error="requestsApproval.errors.requestToBeDeletedIsAlreadyApproved";
				}
			}
		}
		
		String done=request.getParameter("done");
		if(done!=null){
			model.put("done", done);
		}
		log.debug(">>>>>>>>>>>>>>>>>>>>>>> End of referenceData: >>>>>>>>>>>>>>>>>>>>>>>>>>>");
		return model;
	}

	//**************************************** onBind ***********************************************\\	
	protected void onBind(HttpServletRequest request, Object command, BindException errors) throws Exception{
		log.debug(">>>>>>>>>>>>>>>>>>>>>>>>>>>> Start onBind >>>>>>>>>>>>>>>>>>>>>>>>>>>");
		
		
		log.debug(">>>>>>>>>>>>>>>>>>>>>>>>>>>> Start onBind >>>>>>>>>>>>>>>>>>>>>>>>>>>");
	}
//**************************************** onBindAndValidate ***********************************************\\
	protected void onBindAndValidate(HttpServletRequest request, Object command, BindException errors) throws Exception
	{
		log.debug(">>>>>>>>>>>>>>>>>>>>>>>>>>>> Start onBindAndValidate >>>>>>>>>>>>>>>>>>>>>>>>>>>");
		
		log.debug(">>>>>>>>>>>>>>>>>>>>>>>>>>>> End of onBindAndValidate >>>>>>>>>>>>>>>>>>>>>>>>>>>");
	}
	
	//**************************************** onSubmit ***********************************************\\	
	@RequestMapping(method = RequestMethod.POST)
	public ModelAndView processSubmit(HttpServletRequest request,
			@Valid @ModelAttribute("loginUsersRequests") LoginUsersRequests command,
			BindingResult result, SessionStatus status,Model model) {
		
		log.debug(">>>>>>>>>>>>>>>>>>>>>>>>>>>> Start onSubmit: >>>>>>>>>>>>>>>>>>>>>>>>>>>");
		LoginUsersRequests loginUsersRequests=(LoginUsersRequests) command;
		
		Settings settings = (Settings)request.getSession().getAttribute("settings");
		log.debug("settings " + settings);
		boolean checkPostedRequests = settings.getCheckPostedRequests();
		
		String[] requestId=request.getParameterValues("requestId");
//		log.debug("----requestId----"+requestId.length);
		String done="";
		if(requestId!=null && !requestId.equals("")){
			for(int i=0;i<requestId.length;i++){
				loginUsersRequests=(LoginUsersRequests) requestsApprovalManager.getObjectByParameter(LoginUsersRequests.class, "id", Long.parseLong(requestId[i]));
				if(loginUsersRequests!=null && !loginUsersRequests.equals("")){

					log.debug("checkPostedRequests " + checkPostedRequests);
					log.debug("checkPostedRequests " + loginUsersRequests);
					
					if(
							//Lotus
							(checkPostedRequests == true && ((loginUsersRequests.getApproved()==null || loginUsersRequests.getApproved()==0) || loginUsersRequests.getPosted()==0))
							||
							//Lehaa
							(checkPostedRequests == false && (loginUsersRequests.getApproved()==null || loginUsersRequests.getApproved()==0))){	
						log.debug("----loginUsersRequests.getApproved()----"+loginUsersRequests.getApproved()+" ----loginUsersRequests.getPosted()---"+loginUsersRequests.getPosted());
						requestsApprovalManager.removeObject(loginUsersRequests);
						done="true";
					} else{
						done="false";
					}
				}
		
			}
		}
		String url="deleteLoginUsersRequestsForm.html?done="+done;
		
		return new ModelAndView(new RedirectView(url));
	}
}
