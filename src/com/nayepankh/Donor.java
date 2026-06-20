package com.nayepankh;

import java.io.Serializable;

public class Donor implements Serializable {
	private static final long serialVersionUID = 1L;

	private String name;
	private String project;
	private double amount;
	private String date;

	public Donor(String name, String project, double amount, String date) {
		this.name = name;
		this.project = project;
		this.amount = amount;
		this.date = date;
	}

	public String getName() {
		return name;
	}

	public String getProject() {
		return project;
	}

	public double getAmount() {
		return amount;
	}

	public String getDate() {
		return date;
	}

	@Override
	public String toString() {
		return String.format("%s | %s | ₹%.2f | %s", name, project, amount, date);
	}
}