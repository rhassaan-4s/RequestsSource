package com._4s_.security.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table (name = "security_imei")
public class Imei {
	public Imei() {
		// TODO Auto-generated constructor stub
	}

	private static final long serialVersionUID = 1L;
	@Id
	@SequenceGenerator(name = "imeiID", sequenceName = "IMEI_ID", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "imeiID")
	private Long id;
	
	private String imei;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="users")
	private User users;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public User getUsers() {
		return users;
	}

	public void setUsers(User users) {
		this.users = users;
	}
	
	
	
}
