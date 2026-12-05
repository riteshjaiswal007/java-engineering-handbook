package leetcode.tree;

import java.util.*;

class TreeNode {
    int val;
    TreeNodeTraversal left;
    TreeNodeTraversal right;

    TreeNode(int val) {
        this.val = val;
    }
}

public class CompleteBinaryTree {

    public static boolean isCompleteTree(TreeNodeTraversal root) {

        if (root == null) {
            return true;
        }

        Queue<TreeNodeTraversal> queue = new LinkedList<>();
        queue.offer(root);

        boolean nullFound = false;

        while (!queue.isEmpty()) {

            TreeNodeTraversal current = queue.poll();

            if (current == null) {
                nullFound = true;
                continue;
            }

            if (nullFound) {
                return false;
            }

            queue.offer(current.left);
            queue.offer(current.right);
        }

        return true;
    }

    public static void main(String[] args) {

        TreeNodeTraversal root = new TreeNodeTraversal(1);

        root.left = new TreeNodeTraversal(2);
        root.right = new TreeNodeTraversal(3);

        root.left.left = new TreeNodeTraversal(4);
        root.left.right = new TreeNodeTraversal(5);
        root.right.left = new TreeNodeTraversal(6);

        System.out.println(isCompleteTree(root));
    }
}