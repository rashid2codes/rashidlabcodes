//SET 5 . P1
class Calculator<T extends Number>{
    T a,b;
    Calculator(T a, T b){
        this.a = a;
        this.b = b;
    }
    void calculate(){
        double x = a.doubleValue();
        double y = b.doubleValue();
        System.out.println("Addition: " +(x+y));
        System.out.println("Substration: "+(x-y));
        System.out.println("Multilpication: "+(x*y));
        if(y !=0)
        System.out.println("Division: "+(x/y));
    else 
        System.out.println("Division by zero is not allowed.");
    }
}



public class GenericCalculator {
    public static void main(String[] args) {
        Calculator<Integer> c1 = new Calculator<>(20,10);
        c1.calculate();
Calculator<Double> c2 = new Calculator(15.5, 5.0);
c2.calculate();
    }
    
}
