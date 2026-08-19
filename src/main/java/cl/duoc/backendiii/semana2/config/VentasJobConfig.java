package cl.duoc.backendiii.semana2.config;

import cl.duoc.backendiii.semana2.decider.VentasJobDecider;
import cl.duoc.backendiii.semana2.listener.ErrorFileSkipListener;
import cl.duoc.backendiii.semana2.listener.ResumenStepListener;
import cl.duoc.backendiii.semana2.listener.VentasJobListener;
import cl.duoc.backendiii.semana2.model.VentaProcesada;
import cl.duoc.backendiii.semana2.model.VentaSucursal;
import cl.duoc.backendiii.semana2.policy.VentaSkipPolicy;
import cl.duoc.backendiii.semana2.processor.VentaProcessor;
import cl.duoc.backendiii.semana2.reader.VentasCsvReader;
import cl.duoc.backendiii.semana2.writer.ResumenVentasWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Configuración principal del caso FreshMart - Semana 2.
 *
 * A) Configuramos un Job para consolidar ventas diarias.
 * B) Configuramos un Step que lee, valida, procesa y consolida datos.
 * C) Agregamos tolerancia a fallos para no detener todo por una venta mala.
 * D) Agregamos TaskExecutor para procesar chunks en paralelo.
 * E) Agregamos Decider para demostrar control de flujo al terminar.
 */
@Configuration
public class VentasJobConfig {

    /**
     * Reader: lee el archivo de ventas recibido desde las sucursales.
     *
     * A) El CSV simula datos de distintos puntos de venta.
     * B) Cada línea se transforma en un objeto VentaSucursal.
     * C) Todavía no validamos montos ni fechas; eso ocurre en el processor.
     */
    @Bean
    public VentasCsvReader ventasReader() throws IOException {
        return new VentasCsvReader("input/ventas_sucursales.csv");
    }

    /**
     * Processor: valida y transforma cada venta.
     */
    @Bean
    public VentaProcessor ventasProcessor() {
        return new VentaProcessor();
    }

    /**
     * Writer: acumula la información para generar el consolidado final.
     */
    @Bean
    public ResumenVentasWriter resumenVentasWriter() {
        return new ResumenVentasWriter();
    }

    /**
     * SkipPolicy: define qué errores se pueden omitir.
     */
    @Bean
    public VentaSkipPolicy ventaSkipPolicy() {
        return new VentaSkipPolicy();
    }

    /**
     * Decider: permite tomar una decisión según el resultado del Step.
     */
    @Bean
    public VentasJobDecider ventasJobDecider() {
        return new VentasJobDecider();
    }

    /**
     * TaskExecutor para procesamiento paralelo.
     *
     * A) corePoolSize(5): mantenemos 5 hilos base disponibles.
     * B) maxPoolSize(10): permitimos crecer hasta 10 hilos si hay más carga.
     * C) queueCapacity(25): dejamos tareas esperando si todos los hilos están ocupados.
     * D) threadNamePrefix ayuda a reconocer los hilos en los logs.
     */
    @Bean
    public TaskExecutor batchTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("Batch-Thread-");
        // E) Daemon en true permite que la app de consola termine cuando finaliza el Job.
        executor.setDaemon(true);
        executor.initialize();
        return executor;
    }

    /**
     * Step principal.
     *
     * A) chunk(2): procesamos de a dos ventas por transacción.
     * B) faultTolerant(): permitimos manejar errores controlados.
     * C) retryLimit(2): reintentamos errores técnicos transitorios.
     * D) skipPolicy(): indicamos qué errores de negocio se pueden omitir.
     * E) listener(skipListener): registramos ventas malas en errores.csv.
     * F) listener(stepListener): generamos resumen_ventas.csv al terminar.
     * G) taskExecutor(): procesamos chunks en paralelo.
     */
    @Bean
    public Step consolidarVentasStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            VentasCsvReader ventasReader,
            VentaProcessor ventasProcessor,
            ResumenVentasWriter resumenVentasWriter,
            VentaSkipPolicy ventaSkipPolicy,
            ErrorFileSkipListener errorFileSkipListener,
            TaskExecutor batchTaskExecutor
    ) {
        return new StepBuilder("consolidarVentasStep", jobRepository)
                .<VentaSucursal, VentaProcesada>chunk(2, transactionManager)
                .reader(ventasReader)
                .processor(ventasProcessor)
                .writer(resumenVentasWriter)
                .faultTolerant()
                // Reintento para fallas técnicas transitorias, por ejemplo un problema temporal al escribir.
                .retry(IllegalStateException.class)
                .retryLimit(2)
                .skipPolicy(ventaSkipPolicy)
                .listener(errorFileSkipListener)
                .listener(new ResumenStepListener(resumenVentasWriter))
                .taskExecutor(batchTaskExecutor)
                .build();
    }

    /**
     * Job completo.
     *
     * A) RunIdIncrementer permite ejecutar varias veces el mismo Job.
     * B) Primero corre el Step de consolidación.
     * C) Luego pasa por el Decider para revisar si hubo ventas omitidas.
     * D) El listener deja claro en consola cómo terminó el proceso.
     */
    @Bean
    public Job freshMartVentasJob(
            JobRepository jobRepository,
            Step consolidarVentasStep,
            VentasJobDecider ventasJobDecider
    ) {
        return new JobBuilder("freshMartVentasJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(new VentasJobListener())
                .start(consolidarVentasStep)
                .next(ventasJobDecider)
                .end()
                .build();
    }
}
