public class Rider extends Person implements IRider {

	private final String email;
	private final String city;
	
	public Rider (int id , String name , String email, String phoneNumber, String city) {
		super (id, name , phoneNumber);
		this.email = email;
		this.city = city;
	}
	

	public String getEmail() {
		return email;
	}


	public String getHomeCity() {
		return city;
	}

	public int compareTo(IRider other) {
		
		if (ID == other.getId())
			return 0;
		
		return ID > other.getId()? 1 : -1;
			
	}
	
	public String toString() {
    return super.toString()+ ", Rider Email: " + email + ", Rider Home City: " + city;
}

}
