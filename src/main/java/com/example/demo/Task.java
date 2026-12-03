package com.example.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Task {
	
	@Value("${spring.datasource.url}")
	private String URL;
	@Value("${spring.datasource.username}")
	private String USER;
	@Value("${spring.datasource.password}")
	private String PASS;
	
	
	String taskregister = "INSERT INTO task(user_no,title,date,msg) VALUES (?,?,?,?)";
	
	String select = "SELECT no,title,date,msg,completed FROM task WHERE user_no = ?";
	
	String update = "UPDATE task SET completed = 1 WHERE user_no = ? AND  no = ?";
	
	String reset = "UPDATE task SET completed = 0 WHERE user_no = ?";
	
    String deletechack = "SELECT completed FROM task WHERE no = ?";
    
    String eliminate = "DELETE FROM task WHERE user_no = ? AND no = ?";
    
    String edit = "SELECT no,title,date,msg FROM task WHERE no = ? AND user_no = ?";
    
    String latest = "UPDATE task SET title = ?, date = ?, msg = ? WHERE user_no = ? AND no = ?";
	
	public boolean task(TaskBean tb, int user_no) {
		int newUser_no = user_no;
		String newTitle = tb.getTitle();
		String newDate = tb.getDate();
		String newMsg = tb.getMsg();
		
		newTitle = newTitle.trim();
		
		if(newTitle.isEmpty() || newDate.isEmpty()) {
			return true;
		} else {
			
			Connection con = null;
			PreparedStatement ps = null;
			
	try {
		con = DriverManager.getConnection(URL,USER,PASS);
        ps = con.prepareStatement(taskregister);
        ps.setInt(1,newUser_no);
        ps.setString(2, newTitle);
        ps.setString(3, newDate);
        ps.setString(4,newMsg);
        ps.executeUpdate();
        
        return false;
        
		} catch(Exception e) {
		e.printStackTrace();
		return true;
		} finally {
		 try {
			//リソース開放
			if(ps != null)ps.close();
			if(con != null)con.close();
		} catch(Exception e) {
				e.printStackTrace();
		}
		}
	
	
	}

}
	
	// 戻り値の値はArrayListでジェネリックスはTaskBean、DB内の情報をTaskBeanに格納しArryaListにまとめる
	 public ArrayList<TaskBean> select(int user_no){
		 
		 // ArrayListの作成
		 ArrayList<TaskBean> at = new ArrayList<TaskBean>();
		 
		   Connection con = null;
		   PreparedStatement ps = null;
		   ResultSet rs = null;
		   
	try {
		con = DriverManager.getConnection(URL,USER,PASS);
		ps = con.prepareStatement(select);
		ps.setInt(1, user_no);
	    rs = ps.executeQuery();
	    
	    // DB内にある,title,date,msgの情報をrs.getで取得しsetterでTaskBeanオブジェクトtbに格納
	    while(rs.next()) {
	    	TaskBean tb = new TaskBean();
	    	tb.setNo(rs.getInt("no"));
	    	tb.setTitle(rs.getString("title"));
	    	tb.setDate(rs.getString("date"));
	    	tb.setMsg(rs.getString("msg"));
	    	tb.setCompleted(rs.getInt("completed"));
	    	
	    	// title,date,msg,completedの情報を持ったtbをatに格納。
	    	at.add(tb);
	    }
	    // 戻り値がArrayListのためreturn at
	    return at;
	    
	 } catch(Exception e) {
			e.printStackTrace();
			// エラー発生時はからのArrayList atを返す
			return at;
			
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
	 
	 public void reset(int user_no) {
		   Connection con = null;
		   PreparedStatement ps = null;
		   
	  try {
		   con = DriverManager.getConnection(URL,USER,PASS);
		   ps = con.prepareStatement(reset);
		   ps.setInt(1 , user_no);
		   ps.executeUpdate();
	   } catch(Exception e) {
		   e.printStackTrace();
	   } finally {
		   try {
			   if(ps != null)ps.close();
			   if(con != null)con.close();
		   } catch(Exception e) {
			   e.printStackTrace();
		   }
	   }
	   
	 }
	 
	 public void done(int changeNo , int user_no) {
		 
		   Connection con = null;
		   PreparedStatement ps = null;
		   
	   try {
		   con = DriverManager.getConnection(URL,USER,PASS);
		   ps = con.prepareStatement(update);
		   ps.setInt(1 , user_no);
		   ps.setInt(2 , changeNo);
		   ps.executeUpdate();
		   
	   } catch(Exception e) {
		   e.printStackTrace();
	   } finally {
		   try {
			   if(ps != null)ps.close();
			   if(con != null)con.close();
		   } catch(Exception e) {
			   e.printStackTrace();
		   }
	   }
	   
	 }
	 
	 // 完了にチェックが押されているか判断するメソッド。押されていた場合はtrue
	 public boolean delete(int no) {
		 
		 Connection con = null;
		 PreparedStatement ps = null;
		 ResultSet rs = null;
		 
	   try {
		   con = DriverManager.getConnection(URL,USER,PASS);
		   ps = con.prepareStatement(deletechack);
		   ps.setInt(1, no);
		   rs = ps.executeQuery();
		   
		   if(rs.next()) {
			   if(rs.getInt("completed") == 1) {
				   return true;
			   } else {
				   return false;
			   }
		   } else {
			   return false;
		   }
	   } catch(Exception e) {
		   e.printStackTrace();
			// エラー発生時はからのArrayList atを返す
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
	 
	 public void eliminate(int no,int user_no) {
		 
		 Connection con = null;
		 PreparedStatement ps = null;
		 
		 try {
			 con = DriverManager.getConnection(URL,USER,PASS);
			 ps = con.prepareStatement(eliminate);
			 ps.setInt(1,user_no);
			 ps.setInt(2, no);
			 ps.executeUpdate();
		 } catch(Exception e) {
			   e.printStackTrace();
				} finally {
				 try {
					//リソース開放
					if(ps != null)ps.close();
					if(con != null)con.close();
				 } catch(Exception e) {
						e.printStackTrace();
				}
				}
		 
		 
	 }
	 
	 public TaskBean edit(int user_no,int no) {
		 TaskBean tb = new TaskBean();
		 
		 Connection con = null;
		 PreparedStatement ps = null;
		 ResultSet rs = null;
		 
		 try {
			 con = DriverManager.getConnection(URL,USER,PASS);
			 ps = con.prepareStatement(edit);
			 ps.setInt(1,no);
			 ps.setInt(2,user_no);
			 rs = ps.executeQuery();
			 if(rs.next()) {
			  tb.setTitle(rs.getString("title"));
			  tb.setDate(rs.getString("date"));
			  tb.setMsg(rs.getString("msg"));
			  tb.setNo(rs.getInt("no"));
			  }
			 
			 return tb;
		 
		 
	    } catch(Exception e) {
		   e.printStackTrace();
			return tb;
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
	 
	 public void update(int no, int user_no, String newTitle, String newDate, String newMsg) {
		 
		 Connection con = null;
		 PreparedStatement ps = null;
		 
		 try {
			 con = DriverManager.getConnection(URL,USER,PASS);
			 ps = con.prepareStatement(latest);
			 ps.setString(1, newTitle);
			 ps.setString(2, newDate);
			 ps.setString(3, newMsg);
			 ps.setInt(4, user_no);
			 ps.setInt(5, no);
			 ps.executeUpdate();
		 } catch(Exception e) {
			 e.printStackTrace();
		 } finally {
			 try {
				 if(ps != null)ps.close();
				 if(con != null)con.close();
			 } catch(Exception e) {
				 e.printStackTrace();
			 }
		 }
		 
		 
	 }
		   
		   
	   
		 
	 
}
