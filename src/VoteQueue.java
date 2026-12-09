import java.util.NoSuchElementException;
// 1. Pila FIFO Circular
public class VoteQueue {
    public static class LinkedStack {
        static class Node {
            char x;
            Node next;
            Node(char x, Node next){
                this.x=x;
                this.next = next;
            }
        }

        private Node head;
        private int size;
        
        public void push(char x) {
        head = new Node(x,head);
        size++;
        }

        public char pop(){
            if (size==0)
                throw new NoSuchElementException("pila vacia");
            char x = head.x;
            head = head.next;
            size--;
            return x;
        }

        public char peek(){
            if (size == 0)
                throw new NoSuchElementException("pila vacia");
            return head.x; 
            }
        
        public boolean isEmpty() {
            return size ==0;
        }

        public int size() {
            return size;
         }
     }
}

// 2. Cola FIFO circular
