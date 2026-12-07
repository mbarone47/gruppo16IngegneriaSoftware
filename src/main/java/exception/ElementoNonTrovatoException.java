/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package exception;

/**
 *
 * @author mario
 */
public class ElementoNonTrovatoException extends Exception{

    /**
     * Creates a new instance of <code>ElementoNonTrovatoException</code>
     * without detail message.
     */
    public ElementoNonTrovatoException() {
    }

    /**
     * Constructs an instance of <code>ElementoNonTrovatoException</code> with
     * the specified detail message.
     *
     * @param msg the detail message.
     */
    public ElementoNonTrovatoException(String msg) {
        super(msg);
    }
}
