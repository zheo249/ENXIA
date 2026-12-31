/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;

/**
 *
 * @author UX54060
 */

//Dejo los comentarios que me dijo Claude porque ayudan a orientarse por si estas un poco perdido :))))
    /** Informacion adicional que el usuario quiere incluir en el informe. */

    public record ReportOptions(boolean statistics, boolean predictions, boolean summary){
    
        public static ReportOptions none() {
            
            return new ReportOptions(false,false,false);
        }
    }

