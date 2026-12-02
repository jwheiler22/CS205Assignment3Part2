package edu.monmouth.hw3;
//Joe Wheiler s1409757 Dec 2 FA26

import java.io.FileNotFoundException;


import java.io.PrintStream;

import java.util.List;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.util.ListIterator;
import java.util.Map;
import java.util.NoSuchElementException;

import edu.monmouth.owner.Owner;
import edu.monmouth.owner.OwnerException;
import edu.monmouth.vehicle.*;
import java.util.Properties;
import java.io.InputStream;
public class HW3 {
	
	public static void initialize(String[] args) {
		
		// check for 2 command line arguments
		if(args.length != HW3Constants.REQUIREDARGS) {
			System.err.println("Invalid number of args (must be 2: properties filename, data filename)");
			System.exit(HW3Constants.BADARGS);
		}
		
		//load properties from file
		Properties properties = new Properties();
		try {
			InputStream in = new FileInputStream(args[0]);
			try {
				properties.load(in);
			} catch (IOException e) {
				e.printStackTrace();
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		
		
		// redirect STDOUT & STDERR to file name given in constants file
		if (properties.getProperty("LogFileName") != null) {
			try {
				PrintStream redirectStream = new PrintStream(properties.getProperty("LogFileName"));
				System.setOut(redirectStream);
				System.setErr(redirectStream);
			} catch(FileNotFoundException ioe) {
				System.err.println("Cannot redirect stderr and stdout " + ioe.getMessage());
				ioe.printStackTrace();
				System.exit(HW3Constants.BADREDIRECT);
			}
		} else {
			System.err.println("Null property LogFileName");
			System.exit(HW3Constants.BADREDIRECT);
		}
	}
	
	public static void main(String[] args) {
		
		initialize(args); //initialize function
		
		//load properties
		Properties properties = new Properties();
		try {
			InputStream in = new FileInputStream(args[0]);
			try {
				properties.load(in);
			} catch (IOException e) {
				e.printStackTrace();
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		
		//print all properites
		properties.list(System.out);
		
		//create vehicles to test their hashCode() and equals()
		try {
			Vehicle boat1 = new Boat(PowerTypes.ELECTRICITY, 42);
			Vehicle boat2 = new Boat(PowerTypes.ELECTRICITY, 42);
			Vehicle boat3 = new Boat(PowerTypes.GASOLINE, 23);
			
			System.out.println("\nTwo equal boats' hashcodes: " +boat1.hashCode()+ " " +boat2.hashCode()); 
			System.out.println("Two equal boats' .equals: " +boat1.equals(boat2));
			System.out.println("Different boat's hashcode: " +boat3.hashCode()); 
			System.out.println("Different boats' .equals: " +boat1.equals(boat3)+ "\n");
		} catch (BoatException e) {
			e.printStackTrace();
		}
		
		//create hashmap for owner-vehicle pairs
		Map <Owner, Vehicle> hashmap = new HashMap<>();
		
		
		try (BufferedReader br = new BufferedReader(new FileReader(args[1]))) {
			String line; //read each line from input file
			Owner lastOwner = null; Vehicle lastVehicle = null; //store last owner/vehicle to add, for hashmap put
			while ((line = br.readLine()) != null) {
				
				if (properties.getProperty("KeyValueDelimiter") == null) {
					System.err.println("Null property KeyValueDelimiter");
					break;
				}
				
                String[] half = line.split(properties.getProperty("KeyValueDelimiter"));
                //split key/value of each line using delimiter from properties
                
                if (half.length != 2) System.err.println ("Line not formatted correctly"); //error of key/value split incorrect
                
                //check for null property
                else {
                	if (properties.getProperty("DelimiterBetweenOverAndVehicle") == null) {
                		System.err.println("Null property DelimiterBetweenOverAndVehicle");
    					break;
                	}
	                String[] ownerhalf = half[0].split(properties.getProperty("DelimiterBetweenOverAndVehicle"));
	                //split owner data via delimiter from props
	                
	                if (ownerhalf.length != 2) System.err.println ("Line not formatted correctly"); //error if format incorrect
	                else {
		                String name = ownerhalf[0];
		                try {
		                	int yearOfBirth = Integer.parseInt(ownerhalf[1]);
		                	try {
		                    	lastOwner = (new Owner(name, yearOfBirth));
		                    } catch (OwnerException oe) {
		                    	System.out.println(oe.getMessage());
		    					oe.printStackTrace();
		                    }
		                } catch (NumberFormatException e) {
		        	        System.err.println("Non-numeric value as year of birth on this line");
		                }
		                
		                String[] vehiclehalf = half[1].split(properties.getProperty("DelimiterBetweenOverAndVehicle"));
		                //split vehicle data with delimiter
		                PowerTypes p = null;
		                if (vehiclehalf.length != 3) System.err.println ("Line not formatted correctly"); //error if format incorrect
		                else {
		                	//check if boat or car from first part
			                if (vehiclehalf[0].equals("b")) { 
			                	//get power type from second part
			                	if (vehiclehalf[1].equals("ELECTRICITY") || vehiclehalf[1].equals("GASOLINE") || vehiclehalf[1].equals("FUELOIL") || vehiclehalf[1].equals("DEISEL")) {
			                		p = PowerTypes.valueOf(vehiclehalf[1]);            		
				                	//parse int for length in third part
				                	try {
				            	        int i = Integer.parseInt(vehiclehalf[2]);
				            	        try {
				            	        	lastVehicle = (new Boat(p, i));
				            	        	hashmap.put(lastOwner, lastVehicle);
										} catch (BoatException be) {
											System.out.println(be.getMessage());
											be.printStackTrace();
										}
				            	    } catch (NumberFormatException e) {
				            	        System.err.println("Non-numeric value as length on this line");
				            	    }
			                	}
			                	else {
				                	System.err.println("Power type not properly specified on this line");
				                } 
			                }
			                else if (vehiclehalf[0].equals("c")) {
			                	//get power type from second part
			                	if (vehiclehalf[1].equals("ELECTRICITY") || vehiclehalf[1].equals("GASOLINE") || vehiclehalf[1].equals("FUELOIL") || vehiclehalf[1].equals("DEISEL")) {
			                		p = PowerTypes.valueOf(vehiclehalf[1]);
				                	try {
				                		//parse int for size in third part
				            	        int i = Integer.parseInt(vehiclehalf[2]);
				            	        try {
				            	        	lastVehicle = (new Car(p, i));
				            	        	hashmap.put (lastOwner, lastVehicle);
										} catch (CarException ce) {
											System.out.println(ce.getMessage());
											ce.printStackTrace();
										}
				            	    } catch (NumberFormatException e) {
				            	        System.err.println("Non-numeric value as engine size on this line");
				            	    } 	
				                   
			                	}
			                	else {
				                	System.err.println("Power type not properly specified on this line");
				                } 
			                }
			                
			                else {
			                	System.err.println("Vehicle type not properly specified on this line");
			                }
		                }
	                }
                }
                 
            }
			
		} catch (IOException e) {
            e.printStackTrace();
        }
		
		//print number of key-value pairs
		System.out.println("\nNumber of key-value pairs: " +hashmap.size()+"\n");
		
		//print content of each key-value pair
		System.out.println("All key-value pairs:");
		hashmap.forEach((key, value) -> System.out.println(key + " = " + value));
		
		//test contains and remove for a present owner
		try {
			Owner presentOwner = new Owner("Alan Turing", 1912);
			System.out.println("\nContains presentOwner: " +hashmap.containsKey(presentOwner));
			System.out.println("Return value for remove() on presentOwner: " +hashmap.remove(presentOwner));
		} catch (OwnerException oe) {
			System.out.println(oe.getMessage());
			oe.printStackTrace();
		}
		
		System.out.println("\nAll key-value pairs after removal:");
		hashmap.forEach((key, value) -> System.out.println(key + " = " + value));
		
		//test contains and remove for an absent owner
		try {
			Owner absentOwner = new Owner("Ken Thompson", 1943);
			System.out.println("\nContains absentOwner: " +hashmap.containsKey(absentOwner));
			System.out.println("Return value for remove() on absentOwner: " +hashmap.remove(absentOwner));
		} catch (OwnerException oe) {
			System.out.println(oe.getMessage());
			oe.printStackTrace();
		}
		
		//////////////	in-class 12/2	//////////////
		
		//create arraydeque
		Deque<Owner> deque = new ArrayDeque<>();
		
		//populate deque with each key (owner)
		hashmap.forEach((key, value) -> deque.push(key));
		
		//pop and print each element from deque
		System.out.println("\nAll Owners popped from ArrayDeque:\n");
		try {
			while (deque.isEmpty() != true) {
				System.out.println(deque.pop());
			}
		} catch (NoSuchElementException nse) {
			System.out.println(nse.getMessage());
			nse.printStackTrace();
		}	
		
	}

}