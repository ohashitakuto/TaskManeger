package com.example.demo;

import java.util.ArrayList;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;


@Controller
public class RegisterController {
	
	//springbootが管理しているインスタンスを自動的に注入してくれるアノテーション
	@Autowired
	Login login;
	
	@Autowired
	Task task;
	
	
	// /loginの時にlogin.htmlを画面に表示する
	@RequestMapping("/login")
	public String showLogin() {
		return "login";
	}
	
	// /checkの時に入力されたid,passを含んだcheck.htmlを表示する
	// @ModelAttributeによって入力されたID,PASSがBeanに格納される
	@RequestMapping("/check")
	public ModelAndView register(@ModelAttribute RegisterBean rb, ModelAndView m) {
		boolean result = login.register(rb);
		if(result) {
			m.setViewName("error");
			return m;
		} else {
		    m.addObject("rb",rb);
	     	m.setViewName("check");
	    	return m;
	}
	}
	
	// loginで入力されたid,passをLoginクラスに渡して結果によって処理を分岐させる
	@RequestMapping("/main")
	public String login(@ModelAttribute RegisterBean rb, HttpSession session) {
	   boolean checklogin = login.loginresult(rb);
	   if(checklogin) {
		   session.setAttribute("user_no", login.user_no);
		   // ログインが成功した場合は/tasklistを経由してmain画面を表示する
		   return "redirect:/tasklist";
	   } else {
		   return "error2";
	   }
	}
	
	// /registerの時にregister.htmlを表示する
	@RequestMapping("/register")
	public String showRegister() {
		return "register";
	}
	
	@RequestMapping("/add")
	public  String showAdd() {
		return "add";
	}
	
	@RequestMapping("/taskregister")
	// HttpSession 誰がログインしているかを判別するためにlogintableの主キーを保存している
	public String task(@ModelAttribute TaskBean tb,HttpSession session) {
		// getAttribute()はObject型のためint型にキャストする。
		int user_no = (int) session.getAttribute("user_no");
		if(task.task(tb,user_no)) {
			return "error3";
		} else {
			return "redirect:/tasklist";
		}
		
	}
	
	@RequestMapping("/tasklist")
	// Controllerからhtmlにデータを渡すときのパイプ役がModel
	public String tasklist(HttpSession session,Model model) {
		int user_no = (int) session.getAttribute("user_no");
		// 宣言と代入を同時に行う。task.selectでは戻り値としてtitle,date,msgを格納したArrayListが設定されている。
		ArrayList<TaskBean> at = task.select(user_no);
		// DB内にあるデータを格納したArrayList atをtasklistという名前でModelに渡す
		model.addAttribute("tasklist" , at);
		
		return "main";
		}
	
	@RequestMapping("/checkUpdate")
	// RequestParam HTMLから送られてきたデータをControllerの引数として受け取る。今回はcompletedにチェックがついているか
	// required = false,送信データがなくてもエラーにしない。
	public String checkUpdate(HttpSession session,@RequestParam( value = "completed" , required = false) int[] completed) {
		int user_no = (int)session.getAttribute("user_no");
		
		// チェックを外されたものに対しても処理を行えるようにそのユーザーのタスクは全件completed = 0にする
		task.reset(user_no);
		
		// completed != null ひとつ以上でもチェックがついていれば処理を行う
		if(completed != null) {
		for(int i=0 ; i < completed.length ; i++) {
			int changeNo = completed[i];
			// チェックがついているものを主キーnoで判別し、そのタスクのユーザーのみが完了のチェックを押せるようにuser_noも引数として渡す
			task.done(changeNo,user_no);
		  }
	
		}
		return "redirect:/tasklist";
		
    }
	
	@RequestMapping("/delete")
	public String delete(HttpSession session,@RequestParam(value = "deletecheck",required = false) int[] delete) {
		int user_no = (int)session.getAttribute("user_no");
		
		if(delete != null) {
		for( int i = 0 ; i < delete.length ; i++) {
			
			if(task.delete(delete[i])) {
				task.eliminate(delete[i],user_no);
			} else {
			}
		} return "redirect:/tasklist";
	} else {
		return "redirect:/tasklist";
	}
	}
	
	@RequestMapping("/edit")
	public String change(HttpSession session,@RequestParam("no")int no,Model model) {
		int user_no = (int)session.getAttribute("user_no");
		TaskBean tb = task.edit(user_no,no);
		model.addAttribute("editlist",tb);
		return "edit";
		
		
	}
	
	@RequestMapping("/update")
	public String update(HttpSession session, @RequestParam("no")int no,
			                                  @RequestParam("newtitle")String newTitle,
			                                  @RequestParam("newdate")String newDate,
			                                  @RequestParam("newmsg")String newMsg) {
		int user_no = (int)session.getAttribute("user_no");
		
		task.update(no,user_no,newTitle,newDate,newMsg);
		
		
		return "redirect:/tasklist";
	}
	
}




