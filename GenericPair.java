//SET 5.P5
class Pair<K,V>{
    K key;
    V value;
    Pair(K key,V value){
        this.key = key;
        this.value = value;
    }
    K getKey(){
        return key;
    }
    V getValue(){
        return  value;
    }
}


public class GenericPair {
    public static void main(String[] args) {
        Pair<Integer,String> student = new Pair<>(101,"Rashid");
    
    Pair<Integer,Double> employee = new Pair<>(502,35000.0);
    System.out.println("Student Roll: "+ student.getKey());
    System.out.println("Student Name: "+ student.getValue());
    System.out.println("Employee Id: "+ employee.getKey());
    System.out.println("Employee Salary: "+ employee.getValue());
}
}
