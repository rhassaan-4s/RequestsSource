package com._4s_.common.dao;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.persistence.FlushModeType;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.FlushMode;
import org.hibernate.Hibernate;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.MatchMode;
import org.hibernate.engine.spi.SessionImplementor;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com._4s_.common.util.Page;
//import org.springframework.orm.ObjectRetrievalFailureException;
//import org.springframework.orm.hibernate5.HibernateCallback;
//import org.springframework.orm.hibernate3.support.HibernateDaoSupport;
/**
 * This class serves as the Base class for all other DAOs - namely to hold
 * common methods that they might all use. Can be used for standard CRUD
 * operations.</p>
 *
 * <p><a href="BaseDAOHibernate.java.html"><i>View Source</i></a></p>
 *
 * @spring.property name="sessionFactory" ref="sessionFactory"
 **/

@Repository("baseDAO")
public class BaseDAOHibernate implements BaseDAO {//extends HibernateDaoSupport
	protected final Log log = LogFactory.getLog(getClass());

	@Autowired
	private SessionFactory sessionFactory;

	public SessionFactory getSessionFactory() {
		return sessionFactory;}
	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
//	private static Session session = null;
//	public static Session getSession() {
//		return session;
//	}
	private CriteriaBuilder builder;

	public CriteriaBuilder getBuilder() {
	    // lazy init if needed
	    if (builder == null) {
	        builder = sessionFactory.getCriteriaBuilder();
	    }
	    return builder;
	}
	
	
//	public void getCurrentSession(){
//		session = null;
//    	log.debug("$$$$$$$$$$$$$$$$$$getting current session");
//    	log.debug("session factory " + sessionFactory);
//    	try {
//    	    session = sessionFactory.getCurrentSession();
//    	    log.debug("***session available " + session);
//    	    if (session == null || session.isOpen()==false) {
//    	    	session = sessionFactory.openSession();
//    	    }
//    	} catch (HibernateException e) {
//    		log.debug("###Exception#### session not available, will open new session");
//    	    session = sessionFactory.openSession();
//    	    log.debug("***********new session opened****************");
//    	}
//	}
	
	public Session getCurrentSession(){
		return sessionFactory.getCurrentSession();
	}
	
    
//	@Transactional
//    public void init() {
//    	log.debug("###########################initiallizing#####################");
//    	getCurrentSession();
//    	builder = session.getCriteriaBuilder();
//    	log.debug("builder " + builder);
//    }
	
	@PostConstruct
	public void init() {
	    log.debug("###########################initiallizing#####################");
	    // CriteriaBuilder can be obtained from SessionFactory and does not require an open session
	    this.builder = sessionFactory.getCriteriaBuilder();
	    log.debug("criteria builder initialized: " + this.builder);
	}
    
//	    
//    public BaseDAOHibernate() {
//    	log.debug("sess. fact. " + sessionFactory);
//    	log.debug("rana");
//    	builder = getCurrentSession().getCriteriaBuilder();
//	}

//	protected final Session getCurrentSession(){
//		System.out.println("#####session factory " + sessionFactory);
////		if (sessionFactory == null) {
////			try {
////				// A SessionFactory is set up once for an application!
////				String hibernatePropsFilePath = "C:\\Program Files\\Apache Software Foundation\\Tomcat 8.5_Tomcat8_branch\\webapps\\Requests\\WEB-INF\\hibernate.cfg.xml";
////				 File hibernatePropsFile = new File(hibernatePropsFilePath);
////				final StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
////				.configure(hibernatePropsFile) // configures settings from hibernate.cfg.xml
////				.build();
////				sessionFactory = new MetadataSources(registry).buildMetadata().buildSessionFactory();
////				System.out.println("***session factory***"+sessionFactory);
////			} catch (Exception e) {
////				System.out.println(e.getMessage());
////				e.printStackTrace();
////			}
////		}
//		return sessionFactory.getCurrentSession();
//    }
//    
    Integer maxResults = null;
    MatchMode matchMode = MatchMode.START;
    
    /* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#saveObject(java.lang.Object)
	 */
    public void saveObject(Object o) {
    	if (log.isDebugEnabled()) {
    		log.debug("Saving or Updating Object: " + o.toString());
    	}
    	Session s = getCurrentSession();
    	s.saveOrUpdate(o);
    	log.debug("$$$$$$$$$$$$$$$$committed");
    }
  
	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#updateObject(java.lang.Object)
	 */
	public void updateObject(Object o) {
		if (log.isDebugEnabled()) {
			log.debug("Saving or Updating Object: " + o.toString());
		}

		checkFlushMode();
//		if (session == null || session.isOpen()==false) {
//    		getCurrentSession();
//    	}
//		session.update(o);
		getCurrentSession().update(o);
	}

	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#saveObject(java.lang.Object)
	 */
	public void saveObjectWithoutUpdate(Object o) {
		if (log.isDebugEnabled()) {
			log.debug("Saving or Updating Object: " + o.toString());
		}

		checkFlushMode();
//		if (session == null || session.isOpen()==false) {
//    		getCurrentSession();
//    	}
//		session.save(o);
		getCurrentSession().save(o);
	}

	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#getObject(java.lang.Class, java.io.Serializable)
	 */
    public Object getObject(Class clazz,Serializable id) {
        if (log.isDebugEnabled()) {
            log.debug("Getting object of class :"+ clazz +", with id :"+ id);
        }
        try {
//        	Session s = getCurrentSession();
//        	if (session == null || session.isOpen()==false) {
//        		getCurrentSession();
//        	}
        	
        	
//        	System.out.println("%%%%%%%%%%%% Current Session "+session);
//        	Object object = session.get(clazz, id);
        	CriteriaQuery queryCriteria = builder.createQuery(clazz);
        	Root<Object> root = queryCriteria.from(clazz);
        	Predicate restrictions = builder.equal(root.get("id"), id);
        	queryCriteria.select(root).where(restrictions).distinct(true);
        	
//        	System.out.println("%%%%%%%%%%%% Current Session "+session);

//////////////////////////////////////////////////////////////////////////
///
        	SessionImplementor simp = (SessionImplementor) getCurrentSession();
        	log.debug(">>> Hibernate SessionImplementor  = " + simp);
        	log.debug(">>> Hibernate Session Tenant = " + simp.getTenantIdentifier());
        	String tenantId = (simp).getTenantIdentifier();
        	log.debug(">>> Hibernate Session Tenant = " + tenantId);
        	
//////////////////////////////////////////////////////////////////////////
///        	
    		TypedQuery<Object> query = getCurrentSession().createQuery(queryCriteria);
    		List result = query.getResultList();
    		log.debug(result.size() + " results found");
    		
    		return result.isEmpty() ? null : result.get(0);
//        	Object object = query.getSingleResult();
//            if ((object == null)&&(log.isDebugEnabled())) {
//                log.debug("No object found");
//            }
//            else if (log.isDebugEnabled()) {
//                log.debug("Got object :"+ object);
//            }
//        	log.debug("Getting object of class :"+ clazz +" 2");
//        	if (object == null) {
//        		//            throw new ObjectRetrievalFailureException(clazz, id);
//        		try {
//        			throw new Exception("object of class " + clazz.getCanonicalName()+ " with id " + id + " is not found");
//        		} catch (Exception e) {
//        			// TODO Auto-generated catch block
//        			e.printStackTrace();
//        		}
//        	}
//
//        	if (log.isDebugEnabled()) {
//        		log.debug("Got object :"+ object);
//        	}
//        	return object;
        } catch (Exception e) {
//        	e.printStackTrace();
//        	log.debug(e.getClass() + " - " +e.getMessage());
        	StackTraceElement[] stackTrace = e.getStackTrace();
        	System.out.println(e.getClass());
        	System.out.println(e.getMessage());
        	for (int i= 0 ; i < stackTrace.length ; i++) {
        		System.out.println(stackTrace[i]);
        	}
        	try {
				throw e;
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			return null;
		} 
	}

	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#getObjectByParameter(java.lang.Class, java.lang.String, java.lang.Object)
	 */
    public Object getObjectByParameter(Class clazz,final String parameter, final Object value) {
        if (log.isDebugEnabled()) {
//            log.debug("Getting object of class :"+ clazz +", with "+parameter+" :"+ value);
        }
     // Create CriteriaQuery
    	CriteriaQuery queryCriteria = builder.createQuery(clazz);
    	Root<Object> root = queryCriteria.from(clazz);
    	Predicate restrictions = builder.equal(root.get(parameter), value);
    	queryCriteria.select(root).where(restrictions).distinct(true);
    	
//    	if (session !=null) {
//			 session.close();
//			 log.debug("####closed session");
//		 }
//		 if (session == null || session.isOpen()==false) {
//	    		getCurrentSession();
//	    		log.debug("####opened new session");
//	    }
    	Session session = getCurrentSession();
    	System.out.println("%%%%%%%%%%%% Current Session "+session);
    	
		TypedQuery<Object> query = session.createQuery(queryCriteria);
    	Object object = null;
    	try {
    		System.out.println("Flush mode: " + session.getFlushMode());
    		object = query.getSingleResult();
    	} catch (NoResultException e) {
    	    object = null;
    	}
        if ((object == null)&&(log.isDebugEnabled())) {
            log.debug("No object found");
        }
        else if (log.isDebugEnabled()) {
//            log.debug("Got object :"+ object);
        }
        return object;
    }
    
    
    
    /* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#getObjectsByParameter(java.lang.Class, java.lang.String, java.lang.Object)
	 */
    public List getObjectsByParameter(Class clazz,final String parameter, final Object value) {
        if (log.isDebugEnabled()) {
            log.debug("Getting objects of class :"+ clazz +", with "+parameter+" :"+ value);
        }
//        if (session == null || session.isOpen()==false) {
    		Session session = getCurrentSession();
//    	}
        CriteriaQuery queryCriteria = builder.createQuery(clazz);
    	Root<Object> root = queryCriteria.from(clazz);
    	Predicate restrictions = builder.equal(root.get(parameter), value);
    	queryCriteria.select(root).where(restrictions).distinct(true);
    	TypedQuery<Object> query = session.createQuery(queryCriteria);
    	query.setFlushMode(FlushModeType.COMMIT);
        List list =  query.getResultList();
		
        if ((list.size() == 0)&&(log.isDebugEnabled())) {
            log.debug("No objects found");
        }
        else if (log.isDebugEnabled()) {
            log.debug("Got "+list.size()+" objects");
        }
        return list;
    }
    
    public List getObjectsByNullParameter(Class clazz,final String parameter) {
        if (log.isDebugEnabled()) {
            log.debug("Getting objects of class :"+ clazz +", with null "+parameter);
        }
//        if (session == null || session.isOpen()==false) {
        Session session = getCurrentSession();
//    	}
        CriteriaQuery queryCriteria = builder.createQuery(clazz);
    	Root<Object> root = queryCriteria.from(clazz);
    	Predicate restrictions = builder.isNull(root.get(parameter));
    	queryCriteria.select(root).where(restrictions).distinct(true);
    	TypedQuery<Object> query = session.createQuery(queryCriteria);
        List list =  query.getResultList();
        
//		List list = (List)queryCriteria
//				.add(Expression.isNull(parameter))
//				.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY)
//				.list();
		
        if ((list.size() == 0)&&(log.isDebugEnabled())) {
            log.debug("No objects found");
        }
        else if (log.isDebugEnabled()) {
            log.debug("Got "+list.size()+" objects");
        }
        return list;
    }

    /* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#getObjectsLikeParameter(java.lang.Class, java.lang.String, java.lang.String)
	 */
    public List getObjectsLikeParameter(Class clazz, final String parameter, final String value) {
        if (log.isDebugEnabled()) {
            log.debug("Getting object of class :"+ clazz +", with "+parameter+" like :"+ value);
        }
		
        CriteriaQuery queryCriteria = builder.createQuery(clazz);
    	Root<Object> root = queryCriteria.from(clazz);
    	Predicate restrictions = null;
    	if (matchMode.equals(MatchMode.START)) {
    		restrictions = builder.like(root.<String>get(parameter), value+"%");
    	} else if (matchMode.equals(MatchMode.END)) {
    		restrictions = builder.like(root.<String>get(parameter), "%"+value);
    	}
    	queryCriteria.select(root);
    	queryCriteria.where(restrictions);
    	queryCriteria.orderBy(builder.asc(root.get(parameter)));
    	queryCriteria.distinct(true);
    	
    	TypedQuery<Object> query = null;
//    	if (session == null || session.isOpen()==false) {
    	Session session = getCurrentSession();
//    	}
    	if ((maxResults != null) && (maxResults.intValue() > 0)) {
    		query = session.createQuery(queryCriteria).setMaxResults(maxResults.intValue());
    	} else {
    		query = session.createQuery(queryCriteria);
    	}
        List list =  query.getResultList();
        
        if ((list.size() == 0)&&(log.isDebugEnabled())) {
            log.debug("No objects found");
        }
        else if (log.isDebugEnabled()) {
            log.debug("Got "+list.size()+" objects");
        }
        return list;
    }
    
    /* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#getObjectsByCriteria(java.lang.Class, java.util.List)
	 */
    
    //this method need hibernate upgrade methods
//    public List getObjectsByCriteria(final List criterionList) {
//        if (log.isDebugEnabled()) {
//            log.debug("Getting objects of class :"+ clazz +", by criteria");
//        }
//		
//		        Criteria criteria = getCurrentSession().createCriteria(clazz)
//		        Iterator itr = criterionList.iterator();
//		        while (itr.hasNext()) {
//		            criteria.add((Criterion)itr.next());
//		        }
//		        List list = (List)criteria.list();
//		
//        if ((list.size() == 0)&&(log.isDebugEnabled())) {
//            log.debug("No objects found");
//        }
//        else if (log.isDebugEnabled()) {
//            log.debug("Got "+list.size()+" objects");
//        }
//        return list;
//    }
    
    /* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#getObjects(java.lang.Class)
	 */
	public List getObjects(Class clazz) {
		log.warn("############TX active = " +
			    TransactionSynchronizationManager.isActualTransactionActive());
		CriteriaQuery queryCriteria = builder.createQuery(clazz);
		Root<Object> root = queryCriteria.from(clazz);
		queryCriteria.select(root).distinct(true);
//     	if (session == null || session.isOpen()==false) {
		Session session = getCurrentSession();
//    	}
		System.out.println("%%%%%%%%%%%% Current Session " + session);
		TypedQuery<Object> query = session.createQuery(queryCriteria);
		System.out.println("%%%%%%%%%%%% query " + query);
		List list = query.getResultList();

		if ((list.size() == 0) && (log.isDebugEnabled())) {
			log.debug("No objects found");
		} else if (log.isDebugEnabled()) {
			log.debug("Got " + list.size() + " objects");
		}
		return list;
	}
    
    public List getObjectsOrderedByField(Class clazz,final String field) {
    	
    	CriteriaQuery queryCriteria = builder.createQuery(clazz);
      	Root<Object> root = queryCriteria.from(clazz);
      	queryCriteria.select(root);
      	queryCriteria.orderBy(builder.asc(root.get(field)));
      	queryCriteria.distinct(true);
      	Session session =  getCurrentSession();
		
    	System.out.println("%%%%%%%%%%%% Current Session "+session);
      	List list = new ArrayList();
      	TypedQuery<Object> query = null;
		try {
			query = session.createQuery(queryCriteria);
			
		} catch (IllegalStateException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
//			sessionFactory.openSession();
			query = session.createQuery(queryCriteria);
		} finally {
			System.out.println("%%%%%%%%%%%% query "+query);
			list = query.getResultList();
		}
        return list;
    }
	public void removeObject(Object obj) {
		if (log.isDebugEnabled()) {
			log.debug("Removing object :"+ obj.toString());
		}

		checkFlushMode();

//		if (session == null || session.isOpen()==false) {
			Session session = getCurrentSession();
//    	}
//		session.beginTransaction();
		session.delete(obj);
//		 session.getTransaction().commit();
		if (log.isDebugEnabled()) {
			log.debug("Object removed from database");
		}
	}

	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#removeObject(java.lang.Class, java.io.Serializable)
	 */
    public void removeObject(Class clazz, Serializable id) {
        if (log.isDebugEnabled()) {
            log.debug("Removing object of class :"+ clazz +", with id :"+ id);
        }
    	Object obj = getObject(clazz,id);
        if (log.isDebugEnabled()) {
            log.debug("Object to be removed :"+ obj.toString());
        }
        
        checkFlushMode();
        Session session = getCurrentSession();
//        if (session == null || session.isOpen()==false) {
//    		getCurrentSession();
//    	}
		session.delete(obj);
        if (log.isDebugEnabled()) {
            log.debug("Object removed from database");
        }
    }

    /* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#removeObjectByParameter(java.lang.Class, java.lang.String, java.lang.Object)
	 */
    public void removeObjectByParameter(Class clazz, final String parameter, final Object value) {
        if (log.isDebugEnabled()) {
            log.debug("Removing object of class :"+ clazz +", with "+parameter+" :"+ value);
        }
        Object obj = getObjectByParameter(clazz,parameter,value);
        if (log.isDebugEnabled()) {
            log.debug("Object to be removed :"+ obj.toString());
        }
        
        checkFlushMode();

//        if (session == null || session.isOpen()==false) {
        	Session session = getCurrentSession();
//    	}
		session.delete(obj);
        if (log.isDebugEnabled()) {
            log.debug("Object removed from database");
        }
    }

	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#getMaxResults()
	 */
	public Integer getMaxResults() {
		return maxResults;
	}
	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#setMaxResults(java.lang.Integer)
	 */
	public void setMaxResults(Integer maxResults) {
		this.maxResults = maxResults;
	}
	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#setMaxResults(int)
	 */
	public void setMaxResults(int maxResults) {
		this.maxResults = new Integer(maxResults);
	}
	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#getMatchMode()
	 */
	public MatchMode getMatchMode() {
		return matchMode;
	}
	/* (non-Javadoc)
	 * @see com._4s_.commons.dao.BaseDAO2#setMatchMode(org.hibernate.criterion.MatchMode)
	 */
	public void setMatchMode(MatchMode matchMode) {
		this.matchMode = matchMode;
	}

	public void flush() {
//		if (session == null || session.isOpen()==false) {
		Session session = 	getCurrentSession();
//    	}
		session.flush();
	}

	public void setFlushModeNever() {
//		getCurrentSession().setFlushMode(FlushMode.NEVER);
//		if (session == null || session.isOpen()==false) {
		Session session = 	getCurrentSession();
//    	}
		session.setHibernateFlushMode(FlushMode.MANUAL);
	}

	public void setFlushModeAuto() {
//		if (session == null || session.isOpen()==false) {
		Session session = 	getCurrentSession();
//    	}
		session.setHibernateFlushMode(FlushMode.AUTO);
	}

	public void setFlushModeAlways() {
//		if (session == null || session.isOpen()==false) {
		Session session = 	getCurrentSession();
//    	}
		session.setHibernateFlushMode(FlushMode.ALWAYS);
	}

	public void setFlushModeCommit() {
//		if (session == null || session.isOpen()==false) {
			Session session = getCurrentSession();
//    	}
		session.setHibernateFlushMode(FlushMode.COMMIT);
	}

	public FlushMode getFlushMode() {
//		if (session == null || session.isOpen()==false) {
		Session session = getCurrentSession();
//    	}
		Object object = session.getFlushMode();

		FlushMode flushMode = (FlushMode) object;
		return flushMode;
	}

	public void checkFlushMode() {
//        if (getFlushMode().==FlushMode.MANUAL) {
        	setFlushModeCommit();
//        }
	}

	public void detachObject(Object o) {
//		if (session == null || session.isOpen()==false) {
		Session session = getCurrentSession();
//    	}
		session.evict(o);
	}

	public void initializeCollection(Object o) {
		Hibernate.initialize(o);
	}

	public void lock(final Object o){
//		if (session == null || session.isOpen()==false) {
		Session session = getCurrentSession();
//    	}
		session.lock(o,LockMode.NONE);
	}

	public Object getDefaultObject(Class clazz) {
		
		CriteriaQuery queryCriteria = builder.createQuery(clazz);
    	Root<Object> root = queryCriteria.from(clazz);
    	Predicate restrictions = builder.equal(root.get("isDefault"), new Boolean(true));
    	queryCriteria.select(root).where(restrictions).distinct(true);
//    	if (session == null || session.isOpen()==false) {
    	Session session = getCurrentSession();
//    	}
    	TypedQuery<Object> query = session.createQuery(queryCriteria);
    	Object object = query.getSingleResult();
        if ((object == null)&&(log.isDebugEnabled())) {
            log.debug("No object found");
        }
        else if (log.isDebugEnabled()) {
            log.debug("Got object :"+ object);
        }
        return object;
        
	}

	public Object getDefaultObjectByParameter(Class clazz,final String parameter,final Serializable id) {
		CriteriaQuery queryCriteria = builder.createQuery(clazz);
    	Root<Object> root = queryCriteria.from(clazz);
    	List<Predicate> predicates = new ArrayList<Predicate>();
    	Predicate restriction1 = builder.equal(root.get("isDefault"), new Boolean(true));
    	Predicate restriction2 = builder.equal(root.get(parameter).<Long>get("id"),id);
    	predicates.add(restriction1);
    	predicates.add(restriction2);
    	
//    	if (session == null || session.isOpen()==false) {
    		Session session = getCurrentSession();
//    	}
    	queryCriteria.select(root).where(predicates.toArray(new Predicate[]{})).distinct(true);
    	TypedQuery<Object> query = session.createQuery(queryCriteria);
    	Object object = query.getSingleResult();
        if ((object == null)&&(log.isDebugEnabled())) {
            log.debug("No object found");
        }
        else if (log.isDebugEnabled()) {
            log.debug("Got object :"+ object);
        }
        return object;
//        
//			Criteria criteria = getCurrentSession().createCriteria(clazz);
//			criteria.createCriteria(parameter).add(Expression.eq("id",id));
//			criteria.add(Expression.eq("isDefault",new Boolean(true)));
//			return criteria.uniqueResult();
	}
	
	public Object getDefaultObjectByParameter(Class clazz, final String parameter1,final String parameter2,final Serializable id) {
		CriteriaQuery queryCriteria = builder.createQuery(clazz);
    	Root<Object> root = queryCriteria.from(clazz);
    	List<Predicate> predicates = new ArrayList<Predicate>();
    	Predicate restriction1 = builder.equal(root.get("isDefault"), new Boolean(true));
    	Predicate restriction2 = builder.equal(root.get(parameter1).get(parameter2).<Long>get("id"),id);
    	predicates.add(restriction1);
    	predicates.add(restriction2);
    	
//    	if (session == null || session.isOpen()==false) {
    		Session session = getCurrentSession();
//    	}

    	queryCriteria.select(root).where(predicates.toArray(new Predicate[]{})).distinct(true);
    	TypedQuery<Object> query = session.createQuery(queryCriteria);
    	Object object = query.getSingleResult();
        if ((object == null)&&(log.isDebugEnabled())) {
            log.debug("No object found");
        }
        else if (log.isDebugEnabled()) {
            log.debug("Got object :"+ object);
        }
        return object;
		
		
//				Criteria criteria = getCurrentSession().createCriteria(clazz);
//				criteria.createCriteria(parameter1).createCriteria(parameter2).add(Expression.eq("id",id));
//				criteria.add(Expression.eq("isDefault",new Boolean(true)));
//				return criteria.uniqueResult();
}

	public Map getObjectsByParameterForPage(Class clazz, 
			final String parameter, final Object value, final int pageNumber,
			final int pageSize) {
		Page page = new Page();
		Map map = new HashMap();
		CriteriaQuery queryCriteria = builder.createQuery(clazz);
		Root<Object> root = queryCriteria.from(clazz);
		Predicate restrictions = null;
		restrictions = builder.equal(root.<Object>get(parameter), value);
		queryCriteria.select(root);
		queryCriteria.where(restrictions);
		queryCriteria.distinct(true);
		queryCriteria.orderBy(builder.asc(root.get("id")));

//    	if (session == null || session.isOpen()==false) {
    		Session session = getCurrentSession();
//    	}

		TypedQuery<Object> query = null;
		query = session.createQuery(queryCriteria).setMaxResults(pageSize).setFirstResult(pageNumber * pageSize);

		List list =  query.getResultList();
		return page.getPage(map, pageNumber, pageSize);
	        
	        
//		Page page = new Page();
//				Criteria cri = getCurrentSession().createCriteria(clazz);
//				cri.add(Expression.eq(parameter, value)).setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY).setProjection(
//						Projections.projectionList()
//								.add(Projections.rowCount()));
//				Map map = new HashMap();
//				map.put("listSize", cri.list().iterator().next());
//				Criteria cri2 = getCurrentSession().createCriteria(clazz);
//				cri2.add(Expression.eq(parameter, value)).setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY);
//				cri2.addOrder(Property.forName("id").asc());
//				cri2.setFirstResult(pageNumber * pageSize);
//				cri2.setMaxResults(pageSize);				
//				map.put("results", cri2.list());
//		return page.getPage(map,pageNumber,pageSize);
	}
	
	public Map getObjectsOrderedByFieldForPage(Class clazz, 
			final String field, final int pageNumber, final int pageSize) {
		Page page = new Page();
		Map map = new HashMap();
		CriteriaQuery queryCriteria = builder.createQuery(clazz);
		Root<Object> root = queryCriteria.from(clazz);
		Predicate restrictions = null;
//		restrictions = builder.equal(root.<Object>get(parameter), value);
		queryCriteria.select(root);
//		queryCriteria.where(restrictions);
		queryCriteria.distinct(true);
		queryCriteria.orderBy(builder.asc(root.get(field)));

//    	if (session == null || session.isOpen()==false) {
    		Session session = getCurrentSession();
//    	}
		
		TypedQuery<Object> query = null;
		query = session.createQuery(queryCriteria).setMaxResults(pageSize).setFirstResult(pageNumber * pageSize);

		List list =  query.getResultList();
		return page.getPage(map, pageNumber, pageSize);
//		Page page = new Page();
//				Criteria cri = getCurrentSession().createCriteria(clazz);
//				cri.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY)
//						.setProjection(
//								Projections.projectionList().add(
//										Projections.rowCount()));
//				Map map = new HashMap();
//				map.put("listSize", cri.list().iterator().next());
//				Criteria criteria = getCurrentSession().createCriteria(clazz);
//				criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//				criteria.addOrder(Property.forName(field).asc());
//				map.put("results", criteria.setFirstResult(
//						pageNumber * pageSize).setMaxResults(pageSize).list());
//		return page.getPage(map, pageNumber, pageSize);
	}
	
	public List getObjectsByParameterOrderedByFieldList(Class clazz, 
			final String parameter, final Object value,
			final List<String> fieldList) {

//    	if (session == null || session.isOpen()==false) {
    		Session session = getCurrentSession();
//    	}
		
		CriteriaQuery queryCriteria = builder.createQuery(clazz);
		Root<Object> root = queryCriteria.from(clazz);
		Predicate restrictions = null;
		restrictions = builder.equal(root.<Object>get(parameter), value);
		queryCriteria.select(root);
		queryCriteria.where(restrictions);
		queryCriteria.distinct(true);
		for (int i = 0; i < fieldList.size(); i++) {
			queryCriteria.orderBy(builder.desc(root.get(fieldList.get(i))));
		}

		TypedQuery<Object> query = null;
		query = session.createQuery(queryCriteria);

		List list =  query.getResultList();
		return list;
//		Criteria criteria = getCurrentSession().createCriteria(clazz).add(
//				Expression.eq(parameter, value));
//		criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//		for (int i = 0; i < fieldList.size(); i++) {
//			criteria.addOrder(Property.forName(fieldList.get(i)).desc());
//		}
//		List list = (List) criteria.list();
//		return list;
	}
	
	public List getObjectsOrderedByFieldASC(Class clazz, final String field) {
		CriteriaQuery queryCriteria = builder.createQuery(clazz);
		Root<Object> root = queryCriteria.from(clazz);
//		Predicate restrictions = null;
//		restrictions = builder.equal(root.<Object>get(parameter), value);
		queryCriteria.select(root);
//		queryCriteria.where(restrictions);
		queryCriteria.distinct(true);
		queryCriteria.orderBy(builder.asc(root.get(field)));

		TypedQuery<Object> query = null;
//    	if (session == null || session.isOpen()==false) {
    		Session session = getCurrentSession();
//    	}
		query = session.createQuery(queryCriteria);

		List list =  query.getResultList();
		return list;
//		Criteria criteria = getCurrentSession().createCriteria(clazz);
//		criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//		criteria.addOrder(Property.forName(field).asc());
//
//		List list = (List) criteria.list();
//		return list;
	}
	 
	 public Map getObjectsByParameterAndLikeForPage(Class clazz, 
				final String parameter, final Object value,final String parameterLike,final String filter, final int pageNumber,
				final int pageSize) {
		 Page page = new Page();
			Map map = new HashMap();
			CriteriaQuery queryCriteria = builder.createQuery(clazz);
			Root<Object> root = queryCriteria.from(clazz);
			Predicate restrictions = null;
			List<Predicate> predicates = new ArrayList<Predicate>();
			restrictions = builder.equal(root.<Object>get(parameter), value);
			predicates.add(restrictions);
			if(filter !=null && !filter.equals("")){
				Predicate restrictions2 = builder.like(root.<String>get(parameterLike), "%"+filter+"%");
				predicates.add(restrictions2);
				
				
//				cri.add(Expression.ilike(parameterLike, '%'+filter+'%')).setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY).setProjection(
//								Projections.projectionList()
//								.add(Projections.rowCount()));
			} else {
//				cri.setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY).setProjection(
//								Projections.projectionList()
//								.add(Projections.rowCount()));
			}
			queryCriteria.distinct(true);
			
//	    	if (session == null || session.isOpen()==false) {
	    		Session session = getCurrentSession();
//	    	}

			queryCriteria.select(root).where(predicates.toArray(new Predicate[]{})).distinct(true);
			Query<Long> query = session.createQuery(queryCriteria);
	        long count = query.getSingleResult();
	        System.out.println("Count = " + count); 
			
			queryCriteria.select(root);
			queryCriteria.where(restrictions);
			queryCriteria.distinct(true);
			queryCriteria.orderBy(builder.asc(root.get("id")));

			TypedQuery<Object> query2 = null;
			query2 = session.createQuery(queryCriteria).setMaxResults(pageSize).setFirstResult(pageNumber * pageSize);

			List list =  query2.getResultList();
			map.put("listSize", count);
			map.put("results", query2.getResultList());
			return page.getPage(map, pageNumber, pageSize);
			
//			Map map = new HashMap();
//			map.put("listSize", cri.list().iterator().next());
//			Criteria cri2 = getCurrentSession().createCriteria(clazz);
//			cri2.add(Expression.eq(parameter, value));
//			if(filter !=null && !filter.equals("")){
//				cri2.add(Expression.ilike(parameterLike, '%'+filter+'%')).setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY);
//			}else{
//				cri2.setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY);
//			}
//
//			cri2.addOrder(Property.forName("id").asc());
//			cri2.setFirstResult(pageNumber * pageSize);
//			cri2.setMaxResults(pageSize);	
//			map.put("results", cri2.list());
//			return page.getPage(map,pageNumber,pageSize);
			
			
//			
//			Page page = new Page();
//			Criteria cri = getCurrentSession().createCriteria(clazz);
//			cri.add(Expression.eq(parameter, value));
//			if(filter !=null && !filter.equals("")){
//				cri.add(Expression.ilike(parameterLike, '%'+filter+'%')).setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY).setProjection(
//								Projections.projectionList()
//								.add(Projections.rowCount()));
//			}else{
//				cri.setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY).setProjection(
//								Projections.projectionList()
//								.add(Projections.rowCount()));
//			}
//			Map map = new HashMap();
//			map.put("listSize", cri.list().iterator().next());
//			Criteria cri2 = getCurrentSession().createCriteria(clazz);
//			cri2.add(Expression.eq(parameter, value));
//			if(filter !=null && !filter.equals("")){
//				cri2.add(Expression.ilike(parameterLike, '%'+filter+'%')).setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY);
//			}else{
//				cri2.setResultTransformer(
//						Criteria.DISTINCT_ROOT_ENTITY);
//			}
//
//			cri2.addOrder(Property.forName("id").asc());
//			cri2.setFirstResult(pageNumber * pageSize);
//			cri2.setMaxResults(pageSize);	
//			map.put("results", cri2.list());
//			return page.getPage(map,pageNumber,pageSize);
		}
	 
	 
	 ////////////////////////////////////////////////////stopped upgrading hibernate here
	 public Map getObjectsByParameterLikeForPage(Class clazz, final String parameterLike,final String filter, final int pageNumber,
				final int pageSize) {
//			Page page = new Page();
////	    	if (session == null || session.isOpen()==false) {
//			Session session = getCurrentSession();
////	    	}
//			Criteria cri = session.createCriteria(clazz);
//			if (filter != null && !filter.equals("")) {
//				cri.add(Expression.ilike(parameterLike, '%' + filter + '%'))
//						.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY)
//						.setProjection(Projections.projectionList().add(Projections.rowCount()));
//			} else {
//				cri.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY)
//						.setProjection(Projections.projectionList().add(Projections.rowCount()));
//			}
//			Map map = new HashMap();
//			map.put("listSize", cri.list().iterator().next());
//			Criteria cri2 = session.createCriteria(clazz);
//			if (filter != null && !filter.equals("")) {
//				cri2.add(Expression.ilike(parameterLike, '%' + filter + '%'))
//						.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//			} else {
//				cri2.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//			}
//			cri2.addOrder(Property.forName("id").asc());
//			cri2.setFirstResult(pageNumber * pageSize);
//			cri2.setMaxResults(pageSize);
//			map.put("results", cri2.list());
//			return page.getPage(map, pageNumber, pageSize);
		 
		 
		 Page page = new Page();

		 Session session = getCurrentSession();

		 /*
		  * Count Query
		  */
		 CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
		 Root<?> countRoot = countQuery.from(clazz);

		 List<Predicate> countPredicates = new ArrayList<>();

		 if (filter != null && !filter.trim().isEmpty()) {
		     countPredicates.add(
		         builder.like(
		             builder.lower(countRoot.get(parameterLike)),
		             "%" + filter.toLowerCase() + "%"
		         )
		     );
		 }

		 countQuery.select(builder.countDistinct(countRoot));

		 if (!countPredicates.isEmpty()) {
		     countQuery.where(countPredicates.toArray(new Predicate[] {}));
		 }

		 Long listSize = session.createQuery(countQuery).getSingleResult();

		 /*
		  * Data Query
		  */
		 CriteriaQuery dataQuery = builder.createQuery(clazz);
		 Root dataRoot = dataQuery.from(clazz);

		 List<Predicate> dataPredicates = new ArrayList<>();

		 if (filter != null && !filter.trim().isEmpty()) {
		     dataPredicates.add(
		         builder.like(
		             builder.lower(dataRoot.get(parameterLike)),
		             "%" + filter.toLowerCase() + "%"
		         )
		     );
		 }

		 dataQuery.select(dataRoot).distinct(true);

		 if (!dataPredicates.isEmpty()) {
		     dataQuery.where(dataPredicates.toArray(new Predicate[] {}));
		 }

		 dataQuery.orderBy(builder.asc(dataRoot.get("id")));

		 TypedQuery<?> query = session.createQuery(dataQuery);
		 query.setFirstResult(pageNumber * pageSize);
		 query.setMaxResults(pageSize);

		 List<?> results = query.getResultList();

		 /*
		  * Build page result
		  */
		 Map<String, Object> map = new HashMap<>();
		 map.put("listSize", listSize);
		 map.put("results", results);

		 return page.getPage(map, pageNumber, pageSize);
		}

	 public Map getObjectsByParameterAndTwoLikeParamForPage(Class clazz, final String parameter, final Object value,final String firstParameterLike,final String firstFilter,
				final String secondParameterLike,final String secondFilter, final int pageNumber,
				final int pageSize) {
//			Page page = new Page();
////	    	if (session == null || session.isOpen()==false) {
//	    		Session session = getCurrentSession();
////	    	}
//					Criteria cri = session.createCriteria(clazz);
//					cri.add(Expression.eq(parameter, value));
//					cri.add(Expression.ilike(firstParameterLike, '%'+firstFilter+'%'));
//					cri.add(Expression.ilike(secondParameterLike, '%'+secondFilter+'%')).setResultTransformer(
//							Criteria.DISTINCT_ROOT_ENTITY).setProjection(
//							Projections.projectionList()
//									.add(Projections.rowCount()));
//					Map map = new HashMap();
//					map.put("listSize", cri.list().iterator().next());
//					Criteria cri2 = session.createCriteria(clazz);
//					cri2.add(Expression.eq(parameter, value));
//					cri2.add(Expression.ilike(firstParameterLike, '%'+firstFilter+'%'));
//					cri2.add(Expression.ilike(secondParameterLike, '%'+secondFilter+'%')).setResultTransformer(
//							Criteria.DISTINCT_ROOT_ENTITY);
//					cri2.addOrder(Property.forName("id").asc());
//					cri2.setFirstResult(pageNumber * pageSize);
//					cri2.setMaxResults(pageSize);	
//					map.put("results", cri2.list());
//			return page.getPage(map,pageNumber,pageSize);
		 
		 
		 Page page = new Page();

		 CriteriaBuilder builder = getBuilder();
		 Session session = getCurrentSession();

		 /*
		  * Count Query
		  */
		 CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
		 Root<?> countRoot = countQuery.from(clazz);

		 List<Predicate> countPredicates = new ArrayList<>();

		 countPredicates.add(
		     builder.equal(countRoot.get(parameter), value)
		 );

		 countPredicates.add(
		     builder.like(
		         builder.lower(countRoot.get(firstParameterLike)),
		         "%" + firstFilter.toLowerCase() + "%"
		     )
		 );

		 countPredicates.add(
		     builder.like(
		         builder.lower(countRoot.get(secondParameterLike)),
		         "%" + secondFilter.toLowerCase() + "%"
		     )
		 );

		 countQuery.select(builder.countDistinct(countRoot));

		 countQuery.where(countPredicates.toArray(new Predicate[] {}));

		 Long listSize = session.createQuery(countQuery).getSingleResult();

		 /*
		  * Data Query
		  */
		 CriteriaQuery<Object> dataQuery = builder.createQuery(clazz);
		 Root<Object> dataRoot = dataQuery.from(clazz);

		 List<Predicate> dataPredicates = new ArrayList<>();

		 dataPredicates.add(
		     builder.equal(dataRoot.get(parameter), value)
		 );

		 dataPredicates.add(
		     builder.like(
		         builder.lower(dataRoot.get(firstParameterLike)),
		         "%" + firstFilter.toLowerCase() + "%"
		     )
		 );

		 dataPredicates.add(
		     builder.like(
		         builder.lower(dataRoot.get(secondParameterLike)),
		         "%" + secondFilter.toLowerCase() + "%"
		     )
		 );

		 dataQuery.select(dataRoot)
		          .where(dataPredicates.toArray(new Predicate[] {}))
		          .distinct(true)
		          .orderBy(builder.asc(dataRoot.get("id")));

		 TypedQuery<?> query = session.createQuery(dataQuery);

		 query.setFirstResult(pageNumber * pageSize);
		 query.setMaxResults(pageSize);

		 List<?> results = query.getResultList();

		 /*
		  * Build Page
		  */
		 Map<String, Object> map = new HashMap<>();
		 map.put("listSize", listSize);
		 map.put("results", results);

		 return page.getPage(map, pageNumber, pageSize);
		}
	 
	 public Object getObjectByTwoParameters(Class clazz, final String parameter1, final Object value1,final String parameter2, final String value2) {
	        if (log.isDebugEnabled()) {
	            log.debug("Getting object of class :"+ clazz +", with "+parameter1+" :"+ value1);
	            log.debug("Getting object of class :"+ clazz +", with "+parameter2+" :"+ value2);
	        }
	        CriteriaQuery queryCriteria = builder.createQuery(clazz);
	    	Root<Object> root = queryCriteria.from(clazz);
	    	List<Predicate> predicates = new ArrayList<Predicate>();
	    	Predicate restriction1 = builder.equal(root.get(parameter1), value1);
	    	Predicate restriction2 = builder.equal(root.get(parameter2), value2);
	    	predicates.add(restriction1);
	    	predicates.add(restriction2);
//	    	if (session == null || session.isOpen()==false) {
	    		Session session = getCurrentSession();
//	    	}
	    	queryCriteria.select(root).where(predicates.toArray(new Predicate[]{})).distinct(true);
	    	TypedQuery<Object> query = session.createQuery(queryCriteria);
	    	Object object = query.getSingleResult();
	        if ((object == null)&&(log.isDebugEnabled())) {
	            log.debug("No object found");
	        }
	        else if (log.isDebugEnabled()) {
	            log.debug("Got object :"+ object);
	        }
	        return object;
	    }
	 
	 public List getObjectsByParameterOrderedDescByFieldList(Class clazz, final String parameter, final Object value,
			 final List<String> fieldList) {
//	    	if (session == null || session.isOpen()==false) {
//	    		Session session = getCurrentSession();
//	    	}
//		 Criteria criteria = session.createCriteria(clazz).add(
//				 Expression.eq(parameter, value));
//		 criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//		 for (int i = 0; i < fieldList.size(); i++) {
//			 criteria.addOrder(Property.forName(fieldList.get(i)).desc());
//		 }
//		 List list = (List) criteria.list();
//		 return list;
	    		CriteriaBuilder builder = getBuilder();
	    		Session session = getCurrentSession();

	    		CriteriaQuery<Object> queryCriteria = builder.createQuery(clazz);
	    		Root<Object> root = queryCriteria.from(clazz);

	    		List<Predicate> predicates = new ArrayList<>();
	    		predicates.add(
	    		    builder.equal(root.get(parameter), value)
	    		);

	    		List<Order> orders = new ArrayList<>();

	    		for (String field : fieldList) {
	    		    orders.add(builder.desc(root.get(field)));
	    		}

	    		queryCriteria.select(root)
	    		             .where(predicates.toArray(new Predicate[] {}))
	    		             .distinct(true)
	    		             .orderBy(orders);

	    		TypedQuery<?> query = session.createQuery(queryCriteria);

	    		List<?> list = query.getResultList();

	    		return list;
	 }
	 
	 public List getObjectsByTwoParametersOrderedByFieldList(Class clazz, 
				final String parameter1, final Object value1,
				final String parameter2, final Object value2,
				final List<String> fieldList) {
//		 log.debug("$$$session " + session);
//		 log.debug("$$$session " + session.isOpen());
//		 if (session !=null) {
//			 session.close();
//			 log.debug("####closed session");
//		 }
//	    	if (session == null || session.isOpen()==false) {
	    		Session session = getCurrentSession();
//	    	}
		
		 CriteriaQuery queryCriteria = builder.createQuery(clazz);
	    	Root<Object> root = queryCriteria.from(clazz);
	    	Predicate restrictions = builder.equal(root.get(parameter1), value1);
	    	restrictions = builder.and(restrictions,builder.equal(root.get(parameter2), value2));
	    	queryCriteria.select(root).where(restrictions).distinct(true);
	    	
	    	// Build ORDER BY dynamically
	    	if (fieldList != null && !fieldList.isEmpty()) {
	    	    List<Order> orders = new ArrayList<>();

	    	    for (String field : fieldList) {
	    	        orders.add(builder.asc(root.get(field))); // or builder.desc(...)
	    	    }

	    	    queryCriteria.orderBy(orders);
	    	}
	    	////////////////////////////////////////
	    	TypedQuery<Object> query = session.createQuery(queryCriteria);
	        List list =  query.getResultList();
			
	        if ((list.size() == 0)&&(log.isDebugEnabled())) {
	            log.debug("No objects found");
	        }
	        else if (log.isDebugEnabled()) {
	            log.debug("Got "+list.size()+" objects");
	        }
	        
	        
//		 Criteria criteria = getCurrentSession().createCriteria(clazz).add(
//				 Expression.eq(parameter1, value1))
//		 criteria.add (Expression.eq(parameter2, value2));
//		 criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//		 for (int i = 0; i < fieldList.size(); i++) {
//			 criteria.addOrder(Property.forName(fieldList.get(i)).asc());
//		 }
//		 List list = (List) criteria.list();
		 return list;
		}
	 
	 public List getObjectsByThreeParametersOrderedByFieldList(Class clazz, 
				final String parameter1, final Object value1,
				final String parameter2, final Object value2,
				final String parameter3, final Object value3,
				final List<String> fieldList) {

//		 log.debug("$$$session " + session);
//		 log.debug("$$$session " + session.isOpen());
//		 if (session !=null) {
//			 session.close();
//			 log.debug("####closed session");
//		 }
//		 if (session == null || session.isOpen()==false) {
//	    		getCurrentSession();
//	    		log.debug("####opened new session");
//	    }
//	    	if (session == null || session.isOpen()==false) {
	    		Session session = getCurrentSession();
//	    	}
		
		 CriteriaQuery queryCriteria = builder.createQuery(clazz);
	    	Root<Object> root = queryCriteria.from(clazz);
	    	Predicate restrictions = builder.equal(root.get(parameter1), value1);
	    	restrictions = builder.and(restrictions,builder.equal(root.get(parameter2), value2));
	    	restrictions = builder.and(restrictions,builder.equal(root.get(parameter3), value3));
	    	queryCriteria.select(root).where(restrictions).distinct(true);
	    	
	    	TypedQuery<Object> query = session.createQuery(queryCriteria);
	        List list =  query.getResultList();
	        if ((list.size() == 0)&&(log.isDebugEnabled())) {
	            log.debug("No objects found");
	        }
	        else if (log.isDebugEnabled()) {
	            log.debug("Got "+list.size()+" objects");
	        }
	    return list;
//		 Criteria criteria = session.createCriteria(clazz).add(
//				 Expression.eq(parameter1, value1));
//		 criteria.add (Expression.eq(parameter2, value2));
//		 criteria.add (Expression.eq(parameter3, value3));
//		 criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//		 for (int i = 0; i < fieldList.size(); i++) {
//			 criteria.addOrder(Property.forName(fieldList.get(i)).asc());
//		 }
//		 List list = (List) criteria.list();
//		 return list;
	}
	 
	 public List getObjectsByThreeParametersThirdNotNullOrderedByFieldList(Class clazz, 
				final String parameter1, final Object value1,
				final String parameter2, final Object value2,
				final String parameter3, 
				final List<String> fieldList) {

//		 Criteria criteria = session.createCriteria(clazz).add(
//				 Expression.eq(parameter1, value1));
//		 criteria.add (Expression.eq(parameter2, value2));
//		 criteria.add (Expression.isNotNull(parameter3));
//		 criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
//		 for (int i = 0; i < fieldList.size(); i++) {
//			 criteria.addOrder(Property.forName(fieldList.get(i)).asc());
//		 }
//		 List list = (List) criteria.list();
//		 return list;
		 
//		 log.debug("$$$session " + session);
//		 log.debug("$$$session " + session.isOpen());
//		 if (session !=null) {
//			 session.close();
//			 log.debug("####closed session");
//		 }
//		 if (session == null || session.isOpen()==false) {
//	    		getCurrentSession();
//	    		log.debug("####opened new session");
//	    }
//		
//	    	if (session == null || session.isOpen()==false) {
	    		Session session = getCurrentSession();
//	    	}
		 CriteriaQuery queryCriteria = builder.createQuery(clazz);
	    	Root<Object> root = queryCriteria.from(clazz);
	    	Predicate restrictions = builder.equal(root.get(parameter1), value1);
	    	restrictions = builder.and(restrictions,builder.equal(root.get(parameter2), value2));
	    	restrictions = builder.and(restrictions,builder.isNotNull(root.get(parameter3)));
	    	queryCriteria.select(root).where(restrictions).distinct(true);
	    	TypedQuery<Object> query = session.createQuery(queryCriteria);
	        List list =  query.getResultList();
			
	        if ((list.size() == 0)&&(log.isDebugEnabled())) {
	            log.debug("No objects found");
	        }
	        else if (log.isDebugEnabled()) {
	            log.debug("Got "+list.size()+" objects");
	        }
	    return list;
		}
	 
	 public Object getObjectByTwoObjects(Class clazz, final String parameter1, final Object value1,final String parameter2, final Object value2) {
	        if (log.isDebugEnabled()) {
	            log.debug("Getting object of class :"+ clazz +", with "+parameter1+" :"+ value1);
	            log.debug("Getting object of class :"+ clazz +", with "+parameter2+" :"+ value2);
	        }
	        
	        CriteriaQuery queryCriteria = builder.createQuery(clazz);
	    	Root<Object> root = queryCriteria.from(clazz);
	    	List<Predicate> predicates = new ArrayList<Predicate>();
	    	Predicate restriction1 = builder.equal(root.get(parameter1), value1);
	    	Predicate restriction2 = builder.equal(root.get(parameter2), value2);
	    	predicates.add(restriction1);
	    	predicates.add(restriction2);
//	    	if (session == null || session.isOpen()==false) {
	    		Session session = getCurrentSession();
//	    	}
	    	queryCriteria.select(root).where(predicates.toArray(new Predicate[]{})).distinct(true);
	    	TypedQuery<Object> query = session.createQuery(queryCriteria);
	    	Object object = query.getSingleResult();
	        if ((object == null)&&(log.isDebugEnabled())) {
	            log.debug("No object found");
	        }
	        else if (log.isDebugEnabled()) {
	            log.debug("Got object :"+ object);
	        }
	        return object;
	        
//			Object object = session.createCriteria(clazz)
//					.add(Expression.eq(parameter1,value1))
//					.add(Expression.eq(parameter2,value2))
//					.uniqueResult();
//				
//	        if ((object == null)&&(log.isDebugEnabled())) {
//	            log.debug("No object found");
//	        }
//	        else if (log.isDebugEnabled()) {
//	            log.debug("Got object :"+ object);
//	        }
//	        return object;
	    }
	 
	 public List getObjectsByTwoObjects(Class clazz,final String parameter1, final Object value1,final String parameter2, final Object value2) {
		 CriteriaQuery queryCriteria = builder.createQuery(clazz);
	    	Root<Object> root = queryCriteria.from(clazz);
	    	List<Predicate> predicates = new ArrayList<Predicate>();
	    	Predicate restriction1 = builder.equal(root.get(parameter1), value1);
	    	Predicate restriction2 = builder.equal(root.get(parameter2), value2);
	    	predicates.add(restriction1);
	    	predicates.add(restriction2);
//	    	if (session == null || session.isOpen()==false) {
	    		Session session = getCurrentSession();
//	    	}
	    	queryCriteria.select(root).where(predicates.toArray(new Predicate[]{})).distinct(true);
	    	TypedQuery<Object> query = session.createQuery(queryCriteria);
	    	List list = query.getResultList();
	    	 log.debug("Got list :"+ list.size());
//	        if (log.isDebugEnabled()) {
//	            log.debug("Getting object of class :"+ clazz +", with "+parameter1+" :"+ value1);
//	            log.debug("Getting object of class :"+ clazz +", with "+parameter2+" :"+ value2);
//	        }
//	        if (session == null || session.isOpen()==false) {
//	    		getCurrentSession();
//	    	}
//			List list = session.createCriteria(clazz)
//					.add(Expression.eq(parameter1,value1))
//					.add(Expression.eq(parameter2,value2)).list();
//				
//	        if ((list == null)&&(log.isDebugEnabled())) {
//	            log.debug("No list found");
//	        }
//	        else if (log.isDebugEnabled()) {
//	            log.debug("Got list :"+ list.size());
//	        }
	        return list;
	    }
	 
}