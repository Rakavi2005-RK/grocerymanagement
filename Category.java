import java.io.*;
import java.sql.*;

import com.mysql.cj.protocol.Resultset;
class Category{
    private Connection con;
    Category(){
        try{
           con=jdbcConnection.getConnection();
           
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
    }
    
    // add the new category and item
    void add(String categoryName,String[] items,float[] price,float[] quantity)
    {
        try{
           PreparedStatement ps=con.prepareStatement("insert into category (categories) values(?)",Statement.RETURN_GENERATED_KEYS);
            if(items.length != price.length || items.length!=quantity.length){
                System.out.println("value is missing either in items or price or quantity");
                return;
            }
             ps.setString(1, categoryName);
             ps.executeUpdate();
             // getting the last generated id 
             ResultSet result=ps.getGeneratedKeys();
             int id=-1;
             if(result.next()) id=result.getInt(1);
             // inserting into item table
             ps=con.prepareStatement("insert into items (category_id,items,price,quantity) values(?,?,?,?)");
            for(int i=0;i<items.length;i++)
            {
                ps.setInt(1,id);
                ps.setString(2,items[i]);
                ps.setFloat(3,price[i]);
                ps.setFloat(4,quantity[i]);
                ps.addBatch();
            }
            int[] count=ps.executeBatch();
            // checking the add the items are successfull
            if(count.length>0) System.out.println("category added successfully");
  
            else System.out.println("failed to insert the items");  
            ps.close();
            result.close();          
            
        }
        catch(SQLException e){
            e.printStackTrace();
        }
    }

    // edit category name
    public void editCategoryName(String oldcategoryname,String categoryname)
    {
        try{
            PreparedStatement ps=con.prepareStatement("update category set categories=? where categories=?" );
            ps.setString(1,categoryname);
            ps.setString(2,oldcategoryname);
            int count=ps.executeUpdate();
            if(count>0) System.out.println("successfully updated");
            else System.out.println("there something wrong with updating the categories");
            ps.close();
             
        }
        catch(SQLException e){
            e.printStackTrace();
    }}

    // edit the quantity
    public void editItemsquantity(String categoryname,String[] items,float[] quantity){
        try{
            if(items.length!=quantity.length){
                System.out.println("value is missing either in items or quantity");
                return;
            }
            PreparedStatement ps=con.prepareStatement("select id from category where categories=?");
            ps.setString(1,categoryname);
            ResultSet result=ps.executeQuery();
            int id=-1;
            if(result.next()) id=result.getInt(1);
            else {
                System.out.println("category not found");
                return;
            }
            ps=con.prepareStatement("update items set quantity=? where id=? and items=?");
            for(int i=0;i<items.length;i++)
            {
                ps.setFloat(1,quantity[i]);
                ps.setInt(2,id);
                ps.setString(3,items[i]);
                ps.addBatch();
            }
            int[] count=ps.executeBatch();
            if(count.length>0) System.out.println("successfully updated the items quantity");
            else System.out.println("there something wrong with updating the items quantity");
            ps.close();
            result.close();  
        }
        catch(SQLException e){
            e.printStackTrace();
        }
    }

        // edit the price
        public void editItemsprice(String categoryname,String[] items,float[] price){
        try{
            if(items.length!=price.length){
                System.out.println("value is missing either in items or quantity");
                return;
            }
            PreparedStatement ps=con.prepareStatement("select id from category where categories=?");
            ps.setString(1,categoryname);
            ResultSet result=ps.executeQuery();
            int id=-1;
            if(result.next()) id=result.getInt(1);
            else {
                System.out.println("category not found");
                return;
            }
            ps=con.prepareStatement("update items set price=? where id=? and items=?");
            for(int i=0;i<items.length;i++)
            {
                ps.setFloat(1,price[i]);
                ps.setInt(2,id);
                ps.setString(3,items[i]);
                ps.addBatch();
            }
            int[] count=ps.executeBatch();
            if(count.length>0) System.out.println("successfully updated the items quantity");
            else System.out.println("there something wrong with updating the items quantity");
            ps.close();
            result.close();
        }
        catch(SQLException e){
            e.printStackTrace();
        }
    }

    // delete category
    public void delete(String categoryname){
        try{
       PreparedStatement ps=con.prepareStatement("delete from category where categories=?");
        ps.setString(1,categoryname);
        int count=ps.executeUpdate();
        if(count>0) System.out.println("successfully deleted");
        else System.out.println("there something wrong with deleting the categories");
        ps.close();
    }
    catch(Exception e){
        e.printStackTrace();
    }
    }
    // deleting the items

    public void deleteItems(String categoryname,String[] items){
        try{
            if(items.length==0){
                System.out.println("no items to delete");
                return;
            }
            PreparedStatement ps=con.prepareStatement("select id from category where categories=?");
            ps.setString(1,categoryname);
            ResultSet result=ps.executeQuery();
            int id=-1;
            if(result.next()) id=result.getInt(1);
            else {
                System.out.println("category not found");
                return;
            }
            ps=con.prepareStatement("delete from items where id=? and items=?");
            for(int i=0;i<items.length;i++)
            {
                ps.setInt(1,id);
                ps.setString(2,items[i]);
                ps.addBatch();
            }
            int[] count=ps.executeBatch();
            if(count.length>0) System.out.println("successfully deleted the items");
            else System.out.println("there something wrong with deleting the items");
            ps.close();
            result.close();  
        }
        catch(SQLException e){
            e.printStackTrace();
        }
    }

    // showing the items 
    public void showAllCategories(){
        try{
            PreparedStatement ps=con.prepareStatement(("select c.id,c.categories,i.items,i.price,i.quantity from category c join items i on c.id=i.category_id"));
            ResultSet result=ps.executeQuery();
            boolean anydata=false;

            System.out.println("ID\tCategory\tItem\tPrice\tQuantity");
            while(result.next()){
                anydata=true;
                int id=result.getInt("id");
                String category=result.getString("categories");
                String item=result.getString("items");
                float price=result.getFloat("price");
                float quantity=result.getFloat("quantity");
                System.out.println(id+"\t"+category+"\t"+item+"\t"+price+"\t"+quantity);
            }
             if(! anydata)
            { System.out.println("no items in the stock table");
        }
            ps.close();
            result.close();  
    }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
        }
    }
