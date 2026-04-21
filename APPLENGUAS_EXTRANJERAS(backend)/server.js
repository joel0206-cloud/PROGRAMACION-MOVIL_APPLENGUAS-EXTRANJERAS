import express from 'express'
import cors from 'cors'
import dotenv from 'dotenv'
import pool from './db.js'
import multer from 'multer'
import path from 'path'
import fs from 'fs'
import { fileURLToPath } from 'url'

dotenv.config();

// Obtener directorio actual (necesario con módulos ES6)
const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

// Crear carpeta de uploads si no existe
const uploadDir = path.join(__dirname, 'uploads');
if (!fs.existsSync(uploadDir)) {
    fs.mkdirSync(uploadDir, { recursive: true });
}

// Configurar multer
const storage = multer.diskStorage({
    destination: (req, file, cb) => {
        cb(null, uploadDir);
    },
    filename: (req, file, cb) => {
        const uniqueName = Date.now() + '-' + Math.round(Math.random() * 1E9) + path.extname(file.originalname);
        cb(null, uniqueName);
    }
});

const upload = multer({
    storage: storage,
    limits: { fileSize: 50 * 1024 * 1024 }, // 50MB máximo
    fileFilter: (req, file, cb) => {
        const allowedTypes = /pdf|doc|docx|txt|xlsx|xls/;
        const mimetype = allowedTypes.test(file.mimetype);
        const extname = allowedTypes.test(path.extname(file.originalname).toLowerCase());
        if (mimetype && extname) {
            return cb(null, true);
        } else {
            cb(new Error('Solo se permiten archivos: PDF, DOC, DOCX, TXT, XLSX, XLS'));
        }
    }
});

const app = express();

app.use(cors()); // Permite peticiones desde cualquier origen (desarrollo)
app.use(express.json());

// Servir archivos estáticos desde la carpeta uploads
app.use('/uploads', express.static(uploadDir));


app.get('/api', (req, res) => {
    res.json({
    message: 'API APPLENGUAS_EXTRANJERAS funcionando',
    database: process.env.DB_NAME || 'lenguasextranjeras'
    });
});

   //PROFESORES
    //Mostrar profesores
app.get('/api/profesores', async (req, res) => {
    try {
    const [rows] = await pool.execute(
        'SELECT id_profesor, nombre, correo, especialidad FROM profesores ORDER BY id_profesor DESC'
    );
    res.json(rows);
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Login profesor
app.post('/api/profesores/login', async (req, res) => {
    const { correo, contrasena } = req.body;
    try {
    if (!correo || !contrasena) {
        return res.status(400).json({ error: 'Correo y contraseña son obligatorios' });
    }
    const [rows] = await pool.execute(
        'SELECT id_profesor, nombre, correo, especialidad FROM profesores WHERE correo = ? AND contrasena = ?',
        [correo, contrasena]
    );
    if (rows.length === 0) {
        return res.status(401).json({ error: 'Correo o contraseña incorrectos' });
    }
    const profesor = rows[0];
    res.json({
        message: 'Login exitoso',
        rol: 'profesor',
        data: {
        id_profesor: profesor.id_profesor,
        nombre: profesor.nombre,
        correo: profesor.correo,
        especialidad: profesor.especialidad,
        rol: 'profesor'
        }
    });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Agregar nuevo profesor
app.post('/api/profesores', async (req, res) => {
    const { nombre, correo, contrasena, especialidad } = req.body;
    try {
    const [result] = await pool.execute(
        'INSERT INTO profesores (nombre, correo, `contrasena`, especialidad) VALUES (?, ?, ?, ?)',
        [nombre, correo, contrasena, especialidad]
    );
    res.status(201).json({
        message: 'Profesor agregado',
        id_profesor: result.insertId
    });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Actualizar profesor
app.put('/api/profesores/:id', async (req, res) => {
    const { id } = req.params;
    const { nombre, correo, contrasena, especialidad } = req.body;
    try {
    await pool.execute(
        'UPDATE profesores SET nombre = ?, correo = ?, `contrasena` = ?, especialidad = ? WHERE id_profesor = ?',
        [nombre, correo, contrasena, especialidad, id]
    );
    res.json({ message: 'Profesor actualizado' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Eliminar profesor
app.delete('/api/profesores/:id', async (req, res) => {
    const { id } = req.params;
    try {
    await pool.execute('DELETE FROM profesores WHERE id_profesor = ?', [id]);
    res.json({ message: 'Profesor eliminado' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});


   //ALUMNOS
    //Mostrar alumnos
app.get('/api/alumnos', async (req, res) => {
    try {
    const [rows] = await pool.execute(
        'SELECT id_alumno, nombre, correo, matricula, nivel_ingles FROM alumnos ORDER BY id_alumno DESC'
    );
    res.json(rows);
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Login alumno
app.post('/api/alumnos/login', async (req, res) => {
    const { correo, contrasena } = req.body;
    try {
    if (!correo || !contrasena) {
        return res.status(400).json({ error: 'Correo y contraseña son obligatorios' });
    }
    const [rows] = await pool.execute(
        'SELECT id_alumno, nombre, correo, matricula, nivel_ingles FROM alumnos WHERE correo = ? AND contrasena = ?',
        [correo, contrasena]
    );
    if (rows.length === 0) {
        return res.status(401).json({ error: 'Correo o contraseña incorrectos' });
    }
    const alumno = rows[0];
    res.json({
        message: 'Login exitoso',
        rol: 'alumno',
        data: {
        id_alumno: alumno.id_alumno,
        nombre: alumno.nombre,
        correo: alumno.correo,
        matricula: alumno.matricula,
        nivel_ingles: alumno.nivel_ingles,
        rol: 'alumno'
        }
    });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Mostrar alumnos con cursos
app.post('/api/alumnos', async (req, res) => {
    const { nombre, correo, contrasena, matricula, nivel_ingles } = req.body;
    try {
    const [result] = await pool.execute(
        'INSERT INTO alumnos (nombre, correo, `contrasena`, matricula, nivel_ingles) VALUES (?, ?, ?, ?, ?)',
        [nombre, correo, contrasena, matricula, nivel_ingles]
    );
    res.status(201).json({
        message: 'Alumno agregado',
        id_alumno: result.insertId
    });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Actualizar alumno
app.put('/api/alumnos/:id', async (req, res) => {
    const { id } = req.params;
    const { nombre, correo, contrasena, matricula, nivel_ingles } = req.body;
    try {
    await pool.execute(
        'UPDATE alumnos SET nombre = ?, correo = ?, `contrasena` = ?, matricula = ?, nivel_ingles = ? WHERE id_alumno = ?',
        [nombre, correo, contrasena, matricula, nivel_ingles, id]
    );
    res.json({ message: 'Alumno actualizado' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Eliminar alumno
app.delete('/api/alumnos/:id', async (req, res) => {
    const { id } = req.params;
    try {
    await pool.execute('DELETE FROM alumnos WHERE id_alumno = ?', [id]);
    res.json({ message: 'Alumno eliminado' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});


   //CURSOS
    //Mostrar cursos
app.get('/api/cursos', async (req, res) => {
    try {
    const [rows] = await pool.execute(`
        SELECT
        c.id_curso,
        c.nombre,
        c.descripcion,
        c.nivel,
        c.id_profesor,
        p.nombre AS profesor
        FROM cursos c
        LEFT JOIN profesores p ON p.id_profesor = c.id_profesor
        ORDER BY c.id_curso DESC
    `);
    res.json(rows);
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Mostrar cursos con alumnos inscritos
app.post('/api/cursos', async (req, res) => {
    const { nombre, descripcion, nivel, id_profesor } = req.body;
    try {
    const [result] = await pool.execute(
        'INSERT INTO cursos (nombre, descripcion, nivel, id_profesor) VALUES (?, ?, ?, ?)',
        [nombre, descripcion, nivel, id_profesor]
    );
    res.status(201).json({
        message: 'Curso agregado',
        id_curso: result.insertId
    });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Actualizar curso
app.put('/api/cursos/:id', async (req, res) => {
    const { id } = req.params;
    const { nombre, descripcion, nivel, id_profesor } = req.body;
    try {
    const [result] = await pool.execute(
        'UPDATE cursos SET nombre = ?, descripcion = ?, nivel = ?, id_profesor = ? WHERE id_curso = ?',
        [nombre, descripcion, nivel, id_profesor, id]
    );
    if (result.affectedRows === 0) {
        return res.status(404).json({ error: 'Curso no encontrado' });
    }
    res.json({ message: 'Curso actualizado' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Eliminar curso
app.delete('/api/cursos/:id', async (req, res) => {
    const { id } = req.params;
    try {
    const [result] = await pool.execute('DELETE FROM cursos WHERE id_curso = ?', [id]);
    if (result.affectedRows === 0) {
        return res.status(404).json({ error: 'Curso no encontrado' });
    }
    res.json({ message: 'Curso eliminado' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

   //INSCRIPCIONES
    // Listar inscripciones
app.get('/api/inscripciones', async (req, res) => {
    try {
    const [rows] = await pool.execute(`
        SELECT
        i.id_inscripcion,
        i.id_alumno,
        a.nombre AS alumno,
        i.id_curso,
        c.nombre AS curso,
        i.fecha_inscripcion
        FROM inscripciones i
        JOIN alumnos a ON a.id_alumno = i.id_alumno
        JOIN cursos c ON c.id_curso = i.id_curso
        ORDER BY i.id_inscripcion DESC
    `);
    res.json(rows);
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    // Crear inscripción
app.post('/api/inscripciones', async (req, res) => {
    const { id_alumno, id_curso, fecha_inscripcion } = req.body;
    try {
    if (!id_alumno || !id_curso) {
        return res.status(400).json({ error: 'id_alumno e id_curso son obligatorios' });
    }
    const [result] = await pool.execute(
        'INSERT INTO inscripciones (id_alumno, id_curso, fecha_inscripcion) VALUES (?, ?, ?)',
        [id_alumno, id_curso, fecha_inscripcion || new Date().toISOString().slice(0, 10)]
    );
    res.status(201).json({
        message: 'Inscripción creada',
        id_inscripcion: result.insertId
    });
    } catch (error) {
    if (error && error.code === 'ER_DUP_ENTRY') {
        return res.status(409).json({ error: 'El alumno ya está inscrito en este curso' });
    }
    res.status(500).json({ error: error.message });
    }
});

    // Eliminar inscripción
app.delete('/api/inscripciones/:id', async (req, res) => {
    const { id } = req.params;
    try {
    const [result] = await pool.execute('DELETE FROM inscripciones WHERE id_inscripcion = ?', [id]);
    if (result.affectedRows === 0) {
        return res.status(404).json({ error: 'Inscripción no encontrada' });
    }
    res.json({ message: 'Inscripción eliminada' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

   //ACTIVIDADES
    //Mostrar actividades con curso
app.get('/api/actividades', async (req, res) => {
    try {
    const [rows] = await pool.execute(`
        SELECT
        a.id_actividad,
        a.id_curso,
        c.nombre AS curso,
        a.titulo,
        a.descripcion,
        a.fecha_entrega,
        a.material_url
        FROM actividades a
        LEFT JOIN cursos c ON c.id_curso = a.id_curso
        ORDER BY a.id_actividad DESC
    `);
    res.json(rows);
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Agregar actividad a curso
app.post('/api/actividades', async (req, res) => {
    const { id_curso, titulo, descripcion, fecha_entrega, material_url } = req.body;
    try {
    const [result] = await pool.execute(
        'INSERT INTO actividades (id_curso, titulo, descripcion, fecha_entrega, material_url) VALUES (?, ?, ?, ?, ?)',
        [id_curso, titulo, descripcion, fecha_entrega, material_url]
    );
    res.status(201).json({
        message: 'Actividad agregada',
        id_actividad: result.insertId
    });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Actualizar actividad
app.put('/api/actividades/:id', async (req, res) => {
    const { id } = req.params;
    const { titulo, descripcion, fecha_entrega, material_url } = req.body;
    try {
    const [result] = await pool.execute(
        'UPDATE actividades SET titulo = ?, descripcion = ?, fecha_entrega = ?, material_url = ? WHERE id_actividad = ?',
        [titulo, descripcion, fecha_entrega, material_url, id]
    );
    if (result.affectedRows === 0) {
        return res.status(404).json({ error: 'Actividad no encontrada' });
    }
    res.json({ message: 'Actividad actualizada' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Eliminar actividad
app.delete('/api/actividades/:id', async (req, res) => {
    const { id } = req.params;
    try {
    const [result] = await pool.execute('DELETE FROM actividades WHERE id_actividad = ?', [id]);
    if (result.affectedRows === 0) {
        return res.status(404).json({ error: 'Actividad no encontrada' });
    }
    res.json({ message: 'Actividad eliminada' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Subir archivo a actividad
app.post('/api/actividades/:id/upload', upload.single('archivo'), async (req, res) => {
    const { id } = req.params;
    try {
    if (!req.file) {
        return res.status(400).json({ error: 'No se seleccionó archivo' });
    }
    const fileUrl = `/uploads/${req.file.filename}`;
    const [result] = await pool.execute(
        'UPDATE actividades SET material_url = ? WHERE id_actividad = ?',
        [fileUrl, id]
    );
    if (result.affectedRows === 0) {
        // Eliminar archivo si la actividad no existe
        fs.unlinkSync(path.join(uploadDir, req.file.filename));
        return res.status(404).json({ error: 'Actividad no encontrada' });
    }
    res.json({
        message: 'Archivo subido exitosamente',
        material_url: fileUrl
    });
    } catch (error) {
    if (req.file) {
        fs.unlinkSync(path.join(uploadDir, req.file.filename));
    }
    res.status(500).json({ error: error.message });
    }
});

    //Descargar archivo de actividad
app.get('/api/actividades/:id/descargar', async (req, res) => {
    const { id } = req.params;
    try {
    const [rows] = await pool.execute(
        'SELECT material_url FROM actividades WHERE id_actividad = ?',
        [id]
    );
    if (rows.length === 0 || !rows[0].material_url) {
        return res.status(404).json({ error: 'Actividad o archivo no encontrado' });
    }
    const material_url = rows[0].material_url;
    const filePath = path.join(uploadDir, path.basename(material_url));
    
    if (!fs.existsSync(filePath)) {
        return res.status(404).json({ error: 'Archivo no encontrado en el servidor' });
    }
    res.download(filePath);
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

   //ENTREGAS
    //Mostrar entregas con actividad y alumno
app.get('/api/entregas', async (req, res) => {
    try {
    const [rows] = await pool.execute(`
        SELECT
        e.id_entrega,
        e.id_actividad,
        a.titulo AS actividad,
        e.id_alumno,
        al.nombre AS alumno,
        e.archivo_url,
        e.calificacion,
        e.fecha_entrega
        FROM entregas e
        LEFT JOIN actividades a ON a.id_actividad = e.id_actividad
        LEFT JOIN alumnos al ON al.id_alumno = e.id_alumno
        ORDER BY e.id_entrega DESC
    `);
    res.json(rows);
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Agregar entrega de actividad por alumno
app.post('/api/entregas', async (req, res) => {
    const { id_actividad, id_alumno, archivo_url, calificacion, fecha_entrega } = req.body;
    try {
    const [result] = await pool.execute(
        'INSERT INTO entregas (id_actividad, id_alumno, archivo_url, calificacion, fecha_entrega) VALUES (?, ?, ?, ?, ?)',
        [id_actividad, id_alumno, archivo_url, calificacion, fecha_entrega]
    );
    res.status(201).json({
        message: 'Entrega registrada',
        id_entrega: result.insertId
    });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Actualizar calificacion de entrega
app.put('/api/entregas/:id/calificacion', async (req, res) => {
    const { id } = req.params;
    const { calificacion } = req.body;
    try {
    await pool.execute(
        'UPDATE entregas SET calificacion = ? WHERE id_entrega = ?',
        [calificacion, id]
    );
    res.json({ message: 'Calificacion actualizada' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Eliminar entrega
app.delete('/api/entregas/:id', async (req, res) => {
    const { id } = req.params;
    try {
    const [result] = await pool.execute('DELETE FROM entregas WHERE id_entrega = ?', [id]);
    if (result.affectedRows === 0) {
        return res.status(404).json({ error: 'Entrega no encontrada' });
    }
    res.json({ message: 'Entrega eliminada' });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //REPORTES
    //Mostrar reportes con curso y profesor
app.get('/api/reportes', async (req, res) => {
    try {
    const [rows] = await pool.execute(`
        SELECT
        r.id_reporte,
        r.id_curso,
        c.nombre AS curso,
        r.id_profesor,
        p.nombre AS profesor,
        r.contenido,
        r.fecha_generacion
        FROM reportes r
        LEFT JOIN cursos c ON c.id_curso = r.id_curso
        LEFT JOIN profesores p ON p.id_profesor = r.id_profesor
        ORDER BY r.id_reporte DESC
    `);
    res.json(rows);
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //Generar reporte de curso por profesor
app.post('/api/reportes/generar', async (req, res) => {
    const { id_curso, id_profesor } = req.body;

    try {
    const [statsRows] = await pool.execute(`
        SELECT
        c.nombre AS curso,
        COUNT(e.id_entrega) AS total_entregas,
        ROUND(AVG(e.calificacion), 2) AS promedio
        FROM cursos c
        LEFT JOIN actividades a ON a.id_curso = c.id_curso
        LEFT JOIN entregas e ON e.id_actividad = a.id_actividad
        WHERE c.id_curso = ?
        GROUP BY c.id_curso, c.nombre
    `, [id_curso]);

    if (!statsRows.length) {
        return res.status(404).json({ error: 'Curso no encontrado para generar reporte' });
    }

    const stats = statsRows[0];
    const contenido = `Curso: ${stats.curso} | Total entregas: ${stats.total_entregas} | Promedio: ${stats.promedio ?? 'N/A'}`;

    const [insert] = await pool.execute(
        'INSERT INTO reportes (id_curso, id_profesor, contenido, fecha_generacion) VALUES (?, ?, ?, CURDATE())',
        [id_curso, id_profesor, contenido]
    );

    res.status(201).json({
        message: 'Reporte generado',
        id_reporte: insert.insertId,
        contenido
    });
    } catch (error) {
    res.status(500).json({ error: error.message });
    }
});

    //
const PORT = Number(process.env.PORT) || 3001;
app.listen(PORT, '0.0.0.0', () => {
    console.log(`API APPLENGUAS_EXTRANJERAS escuchando en:`);
    console.log(`- Local: http://localhost:${PORT}/api`);
    console.log(`- Red local: http://0.0.0.0:${PORT}/api (reemplaza 0.0.0.0 con tu IP local, ej: 192.168.x.x:${PORT})`);
});
