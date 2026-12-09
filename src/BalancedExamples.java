/*
 * CC-232 - S06: BalancedExamples (Arbol AVL).
 * Estilo adaptado de practicas CC-232 / Open Data Structures (Pat Morin).
 * Invariante AVL: para todo nodo u, |altura(u.left) - altura(u.right)| <= 1
 * y claves en subarbol izquierdo < u.key < claves en subarbol derecho.
 */
public class BalancedExamples {

    public static class AVLTree {
        static class Node {
            int key;
            int height;
            Node left;
            Node right;

            Node(int key) {
                this.key = key;
                this.height = 1;
            }
        }

        private Node root;
        private int size;

        public int size() {
            return size;
        }

        public int height() {
            return height(root);
        }

        private int height(Node u) {
            return u == null ? 0 : u.height;
        }

        private int balanceFactor(Node u) {
            return u == null ? 0 : height(u.left) - height(u.right);
        }

        private void updateHeight(Node u) {
            u.height = 1 + Math.max(height(u.left), height(u.right));
        }

        // Rotacion simple derecha (caso LL)
        private Node rotateRight(Node y) {
            Node x = y.left;
            Node t2 = x.right;

            x.right = y;
            y.left = t2;

            updateHeight(y);
            updateHeight(x);
            return x;
        }

        // Rotacion simple izquierda (caso RR)
        private Node rotateLeft(Node x) {
            Node y = x.right;
            Node t2 = y.left;

            y.left = x;
            x.right = t2;

            updateHeight(x);
            updateHeight(y);
            return y;
        }

        public boolean insert(int key) {
            int before = size;
            root = insertRec(root, key);
            return size > before;
        }

        private Node insertRec(Node u, int key) {
            if (u == null) {
                size++;
                return new Node(key);
            }

            if (key < u.key) {
                u.left = insertRec(u.left, key);
            } else if (key > u.key) {
                u.right = insertRec(u.right, key);
            } else {
                // Clave duplicada: no se duplica ni altera size
                return u;
            }

            updateHeight(u);
            int bf = balanceFactor(u);

            // Caso LL: desbalance izquierdo y clave insertada en subarbol izquierdo de u.left
            if (bf > 1 && key < u.left.key) {
                return rotateRight(u);
            }

            // Caso RR: desbalance derecho y clave insertada en subarbol derecho de u.right
            if (bf < -1 && key > u.right.key) {
                return rotateLeft(u);
            }

            // Caso LR: desbalance izquierdo y clave insertada en subarbol derecho de u.left
            if (bf > 1 && key > u.left.key) {
                u.left = rotateLeft(u.left);
                return rotateRight(u);
            }

            // Caso RL: desbalance derecho y clave insertada en subarbol izquierdo de u.right
            if (bf < -1 && key < u.right.key) {
                u.right = rotateRight(u.right);
                return rotateLeft(u);
            }

            return u;
        }

        public boolean contains(int key) {
            Node curr = root;
            while (curr != null) {
                if (key < curr.key) {
                    curr = curr.left;
                } else if (key > curr.key) {
                    curr = curr.right;
                } else {
                    return true;
                }
            }
            return false;
        }

        public int[] toSortedArray() {
            int[] out = new int[size];
            int[] idx = {0};
            inOrderRec(root, out, idx);
            return out;
        }

        private void inOrderRec(Node u, int[] out, int[] idx) {
            if (u == null) return;
            inOrderRec(u.left, out, idx);
            out[idx[0]++] = u.key;
            inOrderRec(u.right, out, idx);
        }

        public boolean isBalanced() {
            return checkBalancedRec(root) != -1;
        }

        private int checkBalancedRec(Node u) {
            if (u == null) return 0;
            int lh = checkBalancedRec(u.left);
            if (lh == -1) return -1;
            int rh = checkBalancedRec(u.right);
            if (rh == -1) return -1;
            if (Math.abs(lh - rh) > 1) return -1;
            return 1 + Math.max(lh, rh);
        }
    }

    // Indexa ejemplos en un arbol AVL propio y devuelve las claves ordenadas sin duplicados
    public static int[] indexExamples(int[] keys) {
        if (keys == null) {
            throw new IllegalArgumentException("keys no puede ser nulo");
        }
        AVLTree tree = new AVLTree();
        for (int k : keys) {
            tree.insert(k);
        }
        return tree.toSortedArray();
    }
}