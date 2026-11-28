public class BST<K extends Comparable<K>, T> implements IBST<K, T> {
    private BSTNode<K, T> root, current;
    private int size;    
  
    public BST() {
        root = current = null;
        size = 0;
    }

   
    public boolean empty() {
        return root == null;
    }

    public int size() {
        return size;
    }

    public T retrieve() {
        return current.data;
    }

    public boolean findKey(K tkey) {
        BSTNode<K, T> p = root, q = root;
        if (empty())
            return false;
        while (p != null) {
            q = p;
            if (tkey.compareTo(p.key) == 0) {          //  tkey== p.key
                current = p;
                return true;
            } else if (tkey.compareTo(p.key) < 0)       // go to left
                p = p.left;
            else
                p = p.right;
        }
        current = q;                                    // when not found
        return false;
    }

    public boolean insert(K k, T val) {
        BSTNode<K, T> p, q = current;
        if (findKey(k)) {
            current = q;                                
            return false;                              
        }
        p = new BSTNode<K, T>(k, val);
        size++;                                         
        if (empty()) {
            root = current = p;
            return true;
             } else {
            
            if (k.compareTo(current.key) < 0)           
                current.left = p;
            else
                current.right = p;
            current = p;
            return true;
               }
    }

    public boolean removeKey(K key) {
        BooleanWrapper removed = new BooleanWrapper(false);
        BSTNode<K, T> p;
        p = remove_aux(key, root, removed);
        current = root = p;
        if (removed.get()) // if it change and become true
            size--;
        return removed.get();
    }

    private BSTNode<K, T> remove_aux(K key, BSTNode<K, T> p, BooleanWrapper flag) {
        BSTNode<K, T> q, child = null;
        if (p == null)
            return null;
        if (key.compareTo(p.key) < 0)                   
            p.left = remove_aux(key, p.left, flag);     // go to left
        else if (key.compareTo(p.key) > 0)              
            p.right = remove_aux(key, p.right, flag);   // go to right

        else {                                          // key found
            flag.set(true);
            if (p.left != null && p.right != null) {
                q = find_min(p.right);
                p.key = q.key;
                p.data = q.data;
                p.right = remove_aux(q.key, p.right, flag);   //  node case 1 or case 2

            } else {
                if (p.right == null)                    
                    child = p.left;
                else if (p.left == null)                
                    child = p.right;
                return child;
            }
        }
        return p;
    }

    private BSTNode<K, T> find_min(BSTNode<K, T> p) {
        while (p.left != null)
            p = p.left;
        return p;
    }

    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<T>();
        recInOrder(root, result);
        return result;
    }

   
    private void recInOrder(BSTNode<K, T> p, LinkedList<T> result) {   // inorder: left, root, right
        if (p == null)
            return;
        recInOrder(p.left, result);
        result.insert(p.data);                          
        recInOrder(p.right, result);
    }


  
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();
        recRange(root, low, high, result);
        return result;
    }

    private void recRange(BSTNode<K, T> p, K low, K high, LinkedList<T> result) {
        if (p == null)
            return;
        if (low.compareTo(p.key) < 0)
            recRange(p.left, low, high, result);
      
        if (low.compareTo(p.key) <= 0 && p.key.compareTo(high) <= 0)
            result.insert(p.data);
      
        if (p.key.compareTo(high) < 0)
            recRange(p.right, low, high, result);
           }

    public int height() {
        return recHeight(root);
    }

    private int recHeight(BSTNode<K, T> p) {
        if (p == null)
            return 0;
        int left = recHeight(p.left);
        int right = recHeight(p.right);
        return left > right ? left + 1 : right + 1;
    }

    public int nbKeyComp(K key) {
        BSTNode<K, T> p = root;                        
        int count = 0;
        while (p != null) {
            count++;                                    
            if (key.compareTo(p.key) == 0) // found 
                return count;
            else if (key.compareTo(p.key) < 0)
                p = p.left;
            else
                p = p.right;
          
        }
        return count;
    }
}
