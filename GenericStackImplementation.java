//SET 5.P4
import java.util.ArrayList;
class Stack<T> {
    ArrayList<T> list = new ArrayList<>();
    void push(T value){
        list.add(value);
    }
    void pop(){
        if(isEmpty())
            System.out.println("Stack is empty");
        else
            System.out.println("Removed " +list.remove(list.size()-1));
    }
    void peek(){
        if(isEmpty())
            System.out.println("Stack is empty");
        else
              System.out.println("Top " +list.get(list.size()-1));
    }
    boolean isEmpty(){
        return  list.isEmpty();
    }
}
public class GenericStackImplementation {
    public static void main(String[] args) {
        Stack<Integer> s1 = new Stack<>();
        s1.push(10);
        s1.push(20);
        s1.push(30);
        s1.peek();
        s1.pop();
        Stack<String> s2 = new Stack<>();
        s2.push("Java");
        s2.push("Oops");
        s2.peek();
        s2.pop();
    }
    
}
