//SET 5.P3
class Maximum{
    public static <T extends Comparable<T>> T findMax(T a, T b, T c){
        T max = a;
        if(b.compareTo(max)>0)
            max =b;
        if(c.compareTo(max)>0)
            max = c;
        return max;
    }
}
public class GenericMaximum {
    public static void main(String[] args) {
        System.out.println(Maximum.findMax(10, 20, 16));
        System.out.println(Maximum.findMax(5.5, 9.8, 2.2));
        System.out.println(Maximum.findMax("Apple", "Banana", "Mango"));
    }
    
}
