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
public class ArchivioIOException extends Exception{

    /**
     * Creates a new instance of <code>ArchivioIOException</code> without detail
     * message.
     */
    public ArchivioIOException() {
    }

    /**
     * Constructs an instance of <code>ArchivioIOException</code> with the
     * specified detail message.
     *
     * @param msg the detail message.
     */
    public ArchivioIOException(String msg) {
        super(msg);
    }
}
