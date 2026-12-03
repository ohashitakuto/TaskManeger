package com.example.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

//@Valueが入っているクラスを自分でnewすると機能しない。今回の場合はPASSの中身などがnullになる
//@Componentをすることでこのクラスをspringbootが管理してくれるようになる
@Component
public class Login {
	
	//Githubに上げるためにPASSを隠す。application.propertiesに記載した値をString型に格納
	@Value("${spring.datasource.url}")
	private String URL;
	@Value("${spring.datasource.username}")
	private String USER;
	@Value("${spring.datasource.password}")
	private String PASS;
	
	

	
	// ログイン成功時に誰がログインしたかを判別するためにnoをインスタンス変数として格納
	int user_no;
	
	// 入力された新しいIDと同じものを取得するSQL文
	String register ="SELECT * FROM login WHERE Id = ? ";
	// 入力されたものと同じID,PASSを保存するSQL文
	String insert = "INSERT INTO login(Id,Pass) VALUES(?,?)";
	
	// ログイン時に入力されたID,PASSと同じものを取得するSQL文
	String check = "SELECT * FROM login WHERE Id = ? AND Pass = ?";
	
	// RegisterControllerからオブジェクトrbを受け取り、入力されたIDをnewIdに格納
	//IDに重複があるか調べある場合はtrue,ない場合はfalseの戻り値を出したいからboolean型
	public boolean register(RegisterBean rb) {
		String newId = rb.getId();
		String newPass = rb.getPass();
		// trim();Stringクラスで提供されており、先頭末尾の除いてくれる
		newId = newId.trim();
		newPass = newPass.trim();
		// ||（OR演算子）今回はどちらか一方でも空だった場合はfalse
		// isEmptyメソッド、Stringクラスで提供されており受け取った文字列が1文字以上ならfalse
		if(newId.isEmpty() || newPass.isEmpty()) {
			return true;
		} else {
		
		Connection con = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
	
	
	try {
		con = DriverManager.getConnection(URL,USER,PASS);
		ps = con.prepareStatement(register);
		ps.setString(1,newId);
		rs = ps.executeQuery() ;
		
		
		if(rs.next()) {
			//重複がある。Controllerクラスでerror.htmlを出す
			return true;
		} else {
			// psを二回使うためfinaly文のcloseでは一回目のpsがcloseされない二回目のpsを使う前にリソースを開放
			if(rs != null)rs.close();
			if(ps != null)ps.close();
			ps = con.prepareStatement(insert);
			ps.setString(1, newId);
			ps.setString(2, newPass);
			//重複がない。入力されたID、PASSをSQLに保存する
			ps.executeUpdate();
			return false;
		}
	} catch(Exception e) {
		e.printStackTrace();
		return true;
	} finally {
		try {
			//リソース開放
			if(rs != null)rs.close();
			if(ps != null)ps.close();
			if(con != null)con.close();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
		}
	}
	
	public boolean loginresult(RegisterBean rb) {
		String existingId = rb.getId();
		String existingPass = rb.getPass();
		Connection con = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		
		
		try {
			con = DriverManager.getConnection(URL,USER,PASS);
			ps = con.prepareStatement(check);
			ps.setString(1, existingId);
			ps.setString(2, existingPass);
			rs = ps.executeQuery();
			
			if(rs.next()) {
				user_no = rs.getInt("no");
				return true;
			} else {
				return false;
			}
			
		} catch(Exception e) {
			e.printStackTrace();
			return false;
		} finally {
			try {
				//リソース開放
				if(rs != null)rs.close();
				if(ps != null)ps.close();
				if(con != null)con.close();
			} catch(Exception e) {
				e.printStackTrace();
			}
		}
	}
	
	
}