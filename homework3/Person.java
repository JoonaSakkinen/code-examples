
package com.mycompany.homework3;

public abstract class Person {

    private String firstName;
    private String lastName;
    private String birthDate;

    public Person(String lname, String fname) {
        this.lastName = ConstantValues.NO_NAME;
        this.firstName = ConstantValues.NO_NAME;
        setLastName(lname);
        setFirstName(fname);
        this.birthDate = ConstantValues.NO_BIRTHDATE;
    }

    public String getFirstName() {
        if(this.firstName != null){
            return this.firstName;
        }
        return ConstantValues.NO_NAME;
    }

    public void setFirstName(String firstName) {
        if (firstName != null) {
            this.firstName = firstName;
        }
    }

    public String getLastName() {
        if(this.lastName != null){
            return this.lastName;
        }
        return ConstantValues.NO_NAME;
    }

    public void setLastName(String lastName) {
        if (lastName != null) {
            this.lastName = lastName;
        }
    }

    public String getBirthDate() {
        if (this.birthDate != null){
            return this.birthDate;
        }
        return ConstantValues.NO_BIRTHDATE;
    }
    
    public String setBirthDate(String personId) {
        if (personId == null) {
            return "No change";
        }
        PersonID validator = new PersonID();
        String result = validator.setPersonID(personId);
        if (result.equals("Ok")) {
            this.birthDate = validator.getBirthDate();
            return this.birthDate;
        }
        return "No change";
    }
    
    protected int getRandomId(final int min, final int max) {
        if (min > max) {
            return 0;
        }
        return (int) (Math.random() * (max - min + 1)) + min;
    }

    public abstract String getIdString();

}
