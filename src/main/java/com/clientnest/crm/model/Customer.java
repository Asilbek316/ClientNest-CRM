package com.clientnest.crm.model;

/** A customer. contactId is the employee who looks after the customer (may be null). */
public class Customer {
    private int customerId;
    private String name;
    private String phone;
    private String email;
    private String address;
    private char creditRating = 'C';
    private Integer contactId;
    private String contactName;

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public char getCreditRating() { return creditRating; }
    public void setCreditRating(char creditRating) { this.creditRating = creditRating; }
    public Integer getContactId() { return contactId; }
    public void setContactId(Integer contactId) { this.contactId = contactId; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    @Override
    public String toString() { return "#" + customerId + " " + name; }
}
