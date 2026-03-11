package com.klu.ProductDetails;



import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import com.klu.entity.ProductEntity;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {
 // System.out.println("Hello World!");
    	SessionFactory sf = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
    	Session s = sf.openSession();
    	Transaction tx= s.beginTransaction();
    	ProductEntity p1= new ProductEntity( 1,"cleanser", 18, 655);
    	ProductEntity p2= new ProductEntity( 2,"soap", 18, 550);
    	ProductEntity p3= new ProductEntity(3,"powder", 19, 700);
    	ProductEntity p4= new ProductEntity(4,"face wash", 20, 500);
    	s.save(p1);
    	s.save(p2);
    	s.save(p3);
    	s.save(p4);
    	tx.commit();
    	
     	Long count= s.createQuery("select count(id) from ProductEntity",Long.class).getSingleResult();
     	System.out.println("No of records existed in Product table are: "+count );
     	Double sSum=s.createQuery("select sum(price) from ProductEntity",Double.class).getSingleResult();
    
    	System.out.println("Sum of Price paying to all Product is :"+sSum);
    	Double avg=s.createQuery("select avg(Price) from ProductEntity",Double.class).getSingleResult();
    	System.out.println("Average price of the Product is : "+avg);
    	
    	//orderBy
    	List<ProductEntity> records=s.createQuery("from ProductEntity orderby age asc",ProductEntity.class).getResultList();
    	for(ProductEntity p:records) {
    		System.out.println("Product Name:"+	p.getName()+"Product Quantity:"+p.getQuantity()+"Product Price:"+p.getPrice());
    		
    	}
    }
}