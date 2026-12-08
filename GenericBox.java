//SET 5.P2
class Box<T>{
    T value;
    void setValue(T value){
        this.value = value;

    }
    T getValue(){
        return value;
    }
}
public class GenericBox {
    public static void main(String[] args) {
        Box<Integer> b1 = new Box<>();
        Box<Double> b2 = new Box<>();
        Box<String> b3 = new Box<>();
        b1.setValue(100);
        b2.setValue(22.5);
        b3.setValue("Rashid");
        System.out.println(b1.getValue());
        System.out.println(b2.getValue());
        System.out.println(b3.getValue());

    }
    
}
