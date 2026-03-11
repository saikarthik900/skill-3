package com.klu.ProductDetails;

import java.util.List;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;


import com.klu.entity.ProductEntity;


public class HcqlProg {
	public static void main(String[] args) {
		
		SessionFactory sf = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
		Session s=sf.openSession();
		CriteriaBuilder cb=s.getCriteriaBuilder();
		CriteriaQuery<ProductEntity> cq= cb.createQuery(ProductEntity.class);
		Root<ProductEntity> r =cq.from(ProductEntity.class);
    	List<ProductEntity> list= s.createQuery(cq.select(r)).getResultList();
    	//select operation is done using select()
    	for(ProductEntity e:list) {
    		System.out.println(e);
    	}
    	CriteriaQuery<Long> cq1= cb.createQuery(Long.class);
    	Root<ProductEntity> r1= cq1.from(ProductEntity.class);
    	cq1.select(cb.count(r1));
    	Long res=s.createQuery(cq1).getSingleResult();
    	System.out.println("No.of records in a table: "+res);
		
    	// ===================================================
    	// 3. Sort by price
    	// ===================================================

    	// a) Ascending
    	CriteriaQuery<ProductEntity> sortAsc = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r2 = sortAsc.from(ProductEntity.class);
    	sortAsc.select(r2).orderBy(cb.asc(r2.get("price")));
    	System.out.println("\nPrice Ascending:");
    	s.createQuery(sortAsc).getResultList().forEach(System.out::println);

    	// b) Descending
    	CriteriaQuery<ProductEntity> sortDesc = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r3 = sortDesc.from(ProductEntity.class);
    	sortDesc.select(r3).orderBy(cb.desc(r3.get("price")));
    	System.out.println("\nPrice Descending:");
    	s.createQuery(sortDesc).getResultList().forEach(System.out::println);


    	// ===================================================
    	// 4. Sort by quantity (highest first)
    	// ===================================================

    	CriteriaQuery<ProductEntity> qtySort = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r4 = qtySort.from(ProductEntity.class);
    	qtySort.select(r4).orderBy(cb.desc(r4.get("quantity")));
    	System.out.println("\nQuantity Highest First:");
    	s.createQuery(qtySort).getResultList().forEach(System.out::println);


    	// ===================================================
    	// 5. Pagination
    	// ===================================================

    	CriteriaQuery<ProductEntity> pageQuery = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r5 = pageQuery.from(ProductEntity.class);
    	pageQuery.select(r5);

    	System.out.println("\nFirst 3 Products:");
    	s.createQuery(pageQuery)
    	 .setFirstResult(0)
    	 .setMaxResults(3)
    	 .getResultList()
    	 .forEach(System.out::println);

    	System.out.println("\nNext 3 Products:");
    	s.createQuery(pageQuery)
    	 .setFirstResult(3)
    	 .setMaxResults(3)
    	 .getResultList()
    	 .forEach(System.out::println);


    	// ===================================================
    	// 6. Aggregate Operations
    	// ===================================================

    	// a) Count total products (already done above)

    	// b) Count products where quantity > 0
    	CriteriaQuery<Long> countQty = cb.createQuery(Long.class);
    	Root<ProductEntity> r6 = countQty.from(ProductEntity.class);
    	countQty.select(cb.count(r6))
    	        .where(cb.gt(r6.get("quantity"), 0));
    	Long available = s.createQuery(countQty).getSingleResult();
    	System.out.println("Products with quantity > 0: " + available);


    	// d) Min and Max price
    	CriteriaQuery<Object[]> minMaxQuery = cb.createQuery(Object[].class);
    	Root<ProductEntity> r7 = minMaxQuery.from(ProductEntity.class);
    	minMaxQuery.multiselect(
    	        cb.min(r7.get("price")),
    	        cb.max(r7.get("price"))
    	);
    	Object[] minMax = s.createQuery(minMaxQuery).getSingleResult();
    	System.out.println("Minimum Price: " + minMax[0]);
    	System.out.println("Maximum Price: " + minMax[1]);


    	// ===================================================
    	// 7. GROUP BY (using quantity since no description)
    	// ===================================================

    	CriteriaQuery<Object[]> groupQuery = cb.createQuery(Object[].class);
    	Root<ProductEntity> r8 = groupQuery.from(ProductEntity.class);
    	groupQuery.multiselect(
    	        r8.get("quantity"),
    	        cb.count(r8)
    	).groupBy(r8.get("quantity"));

    	System.out.println("\nGroup By Quantity:");
    	List<Object[]> groupList = s.createQuery(groupQuery).getResultList();
    	for (Object[] row : groupList) {
    	    System.out.println("Quantity: " + row[0] + " Count: " + row[1]);
    	}


    	// ===================================================
    	// 8. Filter products within price range
    	// ===================================================

    	CriteriaQuery<ProductEntity> rangeQuery = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r9 = rangeQuery.from(ProductEntity.class);
    	rangeQuery.select(r9)
    	          .where(cb.between(r9.get("price"), 50000f, 80000f));

    	System.out.println("\nProducts between 50000 and 80000:");
    	s.createQuery(rangeQuery).getResultList().forEach(System.out::println);


    	// ===================================================
    	// 9. LIKE Operations
    	// ===================================================

    	// a) Names starting with 'c'
    	CriteriaQuery<ProductEntity> likeStart = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r10 = likeStart.from(ProductEntity.class);
    	likeStart.select(r10)
    	         .where(cb.like(r10.get("name"), "c%"));
    	System.out.println("\nNames starting with 'c':");
    	s.createQuery(likeStart).getResultList().forEach(System.out::println);


    	// b) Names ending with 'r'
    	CriteriaQuery<ProductEntity> likeEnd = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r11 = likeEnd.from(ProductEntity.class);
    	likeEnd.select(r11)
    	       .where(cb.like(r11.get("name"), "%r"));
    	System.out.println("\nNames ending with 'r':");
    	s.createQuery(likeEnd).getResultList().forEach(System.out::println);


    	// c) Names containing 'ea'
    	CriteriaQuery<ProductEntity> likeContain = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r12 = likeContain.from(ProductEntity.class);
    	likeContain.select(r12)
    	           .where(cb.like(r12.get("name"), "%ea%"));
    	System.out.println("\nNames containing 'ea':");
    	s.createQuery(likeContain).getResultList().forEach(System.out::println);


    	// d) Names with exact length 4
    	CriteriaQuery<ProductEntity> lengthQuery = cb.createQuery(ProductEntity.class);
    	Root<ProductEntity> r13 = lengthQuery.from(ProductEntity.class);
    	lengthQuery.select(r13)
    	           .where(cb.equal(cb.length(r13.get("name")), 4));
    	System.out.println("\nNames with exact length 4:");
    	s.createQuery(lengthQuery).getResultList().forEach(System.out::println);
	}

}