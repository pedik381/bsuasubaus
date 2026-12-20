package betelgeise.hack.utils;

import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL11.GL_TRIANGLE_FAN;
import static org.lwjgl.opengl.GL11.glDrawArrays;
import static org.lwjgl.opengl.GL11.glGetInteger;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER_BINDING;
import static org.lwjgl.opengl.GL15.GL_DYNAMIC_DRAW;
import static org.lwjgl.opengl.GL15.glBindBuffer;
import static org.lwjgl.opengl.GL15.glBufferData;
import static org.lwjgl.opengl.GL15.glBufferSubData;
import static org.lwjgl.opengl.GL15.glGenBuffers;
import static org.lwjgl.opengl.GL20.GL_COMPILE_STATUS;
import static org.lwjgl.opengl.GL20.GL_CURRENT_PROGRAM;
import static org.lwjgl.opengl.GL20.GL_FRAGMENT_SHADER;
import static org.lwjgl.opengl.GL20.GL_LINK_STATUS;
import static org.lwjgl.opengl.GL20.GL_VERTEX_SHADER;
import static org.lwjgl.opengl.GL20.glAttachShader;
import static org.lwjgl.opengl.GL20.glCompileShader;
import static org.lwjgl.opengl.GL20.glCreateProgram;
import static org.lwjgl.opengl.GL20.glCreateShader;
import static org.lwjgl.opengl.GL20.glDeleteShader;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glGetProgramInfoLog;
import static org.lwjgl.opengl.GL20.glGetProgrami;
import static org.lwjgl.opengl.GL20.glGetShaderInfoLog;
import static org.lwjgl.opengl.GL20.glGetShaderi;
import static org.lwjgl.opengl.GL20.glGetUniformLocation;
import static org.lwjgl.opengl.GL20.glLinkProgram;
import static org.lwjgl.opengl.GL20.glShaderSource;
import static org.lwjgl.opengl.GL20.glUniform1f;
import static org.lwjgl.opengl.GL20.glUniform1fv;
import static org.lwjgl.opengl.GL20.glUniform1i;
import static org.lwjgl.opengl.GL20.glUniform2f;
import static org.lwjgl.opengl.GL20.glUniform2i;
import static org.lwjgl.opengl.GL20.glUniform3f;
import static org.lwjgl.opengl.GL20.glUniform4f;
import static org.lwjgl.opengl.GL20.glUniformMatrix4fv;
import static org.lwjgl.opengl.GL20.glUseProgram;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.GL_VERTEX_ARRAY_BINDING;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.Minecraft;

public class ShaderUtil {

    private static final String FRAGMENT_HEADER = "#version 330 core\nin vec2 vTexCoord;\nout vec4 fragColor;\n";

    private static final String DEFAULT_VERTEX = """
            #version 330 core
            layout(location = 0) in vec2 position;
            layout(location = 1) in vec2 texCoord;
            uniform mat4 projection;
            out vec2 vTexCoord;
            void main() {
                vTexCoord = texCoord;
                gl_Position = projection * vec4(position, 0.0, 1.0);
            }
            """;

    private static final String KAWASE_UP_GLOW = """
            uniform sampler2D inTexture, textureToCheck;
            uniform vec2 halfpixel, offset, iResolution;
            uniform bool check;
            uniform float lastPass;
            uniform float exposure;

            void main() {
                if (check && texture(textureToCheck, vTexCoord).a != 0.0) discard;
                vec2 uv = vec2(gl_FragCoord.xy / iResolution);

                vec4 sum = texture(inTexture, uv + vec2(-halfpixel.x * 2.0, 0.0) * offset);
                sum.rgb *= sum.a;
                vec4 smpl1 = texture(inTexture, uv + vec2(-halfpixel.x, halfpixel.y) * offset);
                smpl1.rgb *= smpl1.a;
                sum += smpl1 * 2.0;
                vec4 smp2 = texture(inTexture, uv + vec2(0.0, halfpixel.y * 2.0) * offset);
                smp2.rgb *= smp2.a;
                sum += smp2;
                vec4 smp3 = texture(inTexture, uv + vec2(halfpixel.x, halfpixel.y) * offset);
                smp3.rgb *= smp3.a;
                sum += smp3 * 2.0;
                vec4 smp4 = texture(inTexture, uv + vec2(halfpixel.x * 2.0, 0.0) * offset);
                smp4.rgb *= smp4.a;
                sum += smp4;
                vec4 smp5 = texture(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);
                smp5.rgb *= smp5.a;
                sum += smp5 * 2.0;
                vec4 smp6 = texture(inTexture, uv + vec2(0.0, -halfpixel.y * 2.0) * offset);
                smp6.rgb *= smp6.a;
                sum += smp6;
                vec4 smp7 = texture(inTexture, uv + vec2(-halfpixel.x, -halfpixel.y) * offset);
                smp7.rgb *= smp7.a;
                sum += smp7 * 2.0;
                vec4 result = sum / 12.0;
                fragColor = vec4(result.rgb / result.a, mix(result.a, 1.0 - exp(-result.a * exposure), step(0.0, lastPass)));
            }
            """;

    private static final String GLOW = """
            uniform sampler2D textureIn, textureToCheck;
            uniform vec2 texelSize, direction;
            uniform vec3 color;
            uniform bool avoidTexture;
            uniform float exposure, radius;
            uniform float weights[256];

            void main() {
                vec2 offset = direction * texelSize;
                if (direction.y == 1.0 && avoidTexture) {
                    if (texture(textureToCheck, vTexCoord).a != 0.0) discard;
                }
                vec4 innerColor = texture(textureIn, vTexCoord);
                innerColor.rgb *= innerColor.a;
                innerColor *= weights[0];
                for (float r = 1.0; r <= radius; r++) {
                    vec4 colorCurrent1 = texture(textureIn, vTexCoord + offset * r);
                    vec4 colorCurrent2 = texture(textureIn, vTexCoord - offset * r);

                    colorCurrent1.rgb *= colorCurrent1.a;
                    colorCurrent2.rgb *= colorCurrent2.a;

                    innerColor += (colorCurrent1 + colorCurrent2) * weights[int(r)];
                }

                fragColor = vec4(innerColor.rgb / innerColor.a, mix(innerColor.a, 1.0 - exp(-innerColor.a * exposure), step(0.0, direction.y)));
            }
            """;

    private static final String CHAMS = """
            uniform sampler2D textureIn;
            uniform vec4 color;

            void main() {
                float alpha = texture(textureIn, vTexCoord).a;
                fragColor = vec4(color.rgb, color.a * mix(0.0, alpha, step(0.0, alpha)));
            }
            """;

    private static final String ROUND_RECT_TEXTURE = """
            uniform vec2 location, rectSize;
            uniform sampler2D textureIn;
            uniform float radius, alpha;

            float roundedBoxSDF(vec2 centerPos, vec2 size, float radius) {
                return length(max(abs(centerPos) - size, 0.)) - radius;
            }

            void main() {
                float dist = roundedBoxSDF((rectSize * .5) - (vTexCoord * rectSize), (rectSize * .5) - radius - 1., radius);
                float smoothedAlpha = (1.0 - smoothstep(0.0, 2.0, dist)) * alpha;
                fragColor = vec4(texture(textureIn, vTexCoord).rgb, smoothedAlpha);
            }
            """;

    private static final String ROUND_RECT_OUTLINE = """
            uniform vec2 location, rectSize;
            uniform vec4 color, outlineColor;
            uniform float radius, outlineThickness;

            float roundedSDF(vec2 centerPos, vec2 size, float radius) {
                return length(max(abs(centerPos) - size + radius, 0.0)) - radius;
            }

            void main() {
                float dist = roundedSDF(gl_FragCoord.xy - location - (rectSize * .5), (rectSize * .5) + (outlineThickness * .5) - 1.0, radius);

                float blendAmount = smoothstep(0., 2., abs(dist) - (outlineThickness * .5));

                vec4 insideColor = (dist < 0.) ? color : vec4(outlineColor.rgb, 0.0);
                fragColor = mix(outlineColor, insideColor, blendAmount);
            }
            """;

    private static final String ROUND_RECT_OUTLINE_GRADIENT = """
            uniform vec2 location, rectSize;
            uniform vec4 color;
            uniform vec4 outlineColor1, outlineColor2, outlineColor3, outlineColor4;
            uniform float radius, outlineThickness;

            float roundedSDF(vec2 centerPos, vec2 size, float radius) {
                return length(max(abs(centerPos) - size + radius, 0.0)) - radius;
            }

            vec4 createGradient(vec2 coords, vec4 color1, vec4 color2, vec4 color3, vec4 color4) {
                return mix(mix(color1, color2, coords.y), mix(color3, color4, coords.y), coords.x);
            }

            void main() {
                vec2 st = (gl_FragCoord.xy - location) / rectSize;
                vec4 gradientOutlineColor = createGradient(st, outlineColor1, outlineColor2, outlineColor3, outlineColor4);

                float dist = roundedSDF(gl_FragCoord.xy - location - (rectSize * .5), (rectSize * .5) + (outlineThickness * 0.5) - 1.0, radius);
                float thickness = max(outlineThickness, 0.05);
                float blendAmount = smoothstep(0., 2., abs(dist) - (thickness * .5));

                vec4 insideColor = (dist < 0.) ? color : vec4(gradientOutlineColor.rgb, 0.0);
                fragColor = mix(gradientOutlineColor, insideColor, blendAmount);
            }
            """;

    private static final String KAWASE_UP_BLOOM = """
            uniform sampler2D inTexture, textureToCheck;
            uniform vec2 halfpixel, offset, iResolution;
            uniform int check;

            void main() {
                vec2 uv = vec2(gl_FragCoord.xy / iResolution);

                vec4 sum = texture(inTexture, uv + vec2(-halfpixel.x * 2.0, 0.0) * offset);
                sum.rgb *= sum.a;
                vec4 smpl1 = texture(inTexture, uv + vec2(-halfpixel.x, halfpixel.y) * offset);
                smpl1.rgb *= smpl1.a;
                sum += smpl1 * 2.0;
                vec4 smp2 = texture(inTexture, uv + vec2(0.0, halfpixel.y * 2.0) * offset);
                smp2.rgb *= smp2.a;
                sum += smp2;
                vec4 smp3 = texture(inTexture, uv + vec2(halfpixel.x, halfpixel.y) * offset);
                smp3.rgb *= smp3.a;
                sum += smp3 * 2.0;
                vec4 smp4 = texture(inTexture, uv + vec2(halfpixel.x * 2.0, 0.0) * offset);
                smp4.rgb *= smp4.a;
                sum += smp4;
                vec4 smp5 = texture(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);
                smp5.rgb *= smp5.a;
                sum += smp5 * 2.0;
                vec4 smp6 = texture(inTexture, uv + vec2(0.0, -halfpixel.y * 2.0) * offset);
                smp6.rgb *= smp6.a;
                sum += smp6;
                vec4 smp7 = texture(inTexture, uv + vec2(-halfpixel.x, -halfpixel.y) * offset);
                smp7.rgb *= smp7.a;
                sum += smp7 * 2.0;
                vec4 result = sum / 12.0;
                fragColor = vec4(result.rgb / result.a, mix(result.a, result.a * (1.0 - texture(textureToCheck, vTexCoord).a), float(check)));
            }
            """;

    private static final String KAWASE_DOWN_BLOOM = """
            uniform sampler2D inTexture;
            uniform vec2 offset, halfpixel, iResolution;

            void main() {
                vec2 uv = vec2(gl_FragCoord.xy / iResolution);
                vec4 sum = texture(inTexture, vTexCoord);
                sum.rgb *= sum.a;
                sum *= 4.0;
                vec4 smp1 = texture(inTexture, uv - halfpixel.xy * offset);
                smp1.rgb *= smp1.a;
                sum += smp1;
                vec4 smp2 = texture(inTexture, uv + halfpixel.xy * offset);
                smp2.rgb *= smp2.a;
                sum += smp2;
                vec4 smp3 = texture(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);
                smp3.rgb *= smp3.a;
                sum += smp3;
                vec4 smp4 = texture(inTexture, uv - vec2(halfpixel.x, -halfpixel.y) * offset);
                smp4.rgb *= smp4.a;
                sum += smp4;
                vec4 result = sum / 8.0;
                fragColor = vec4(result.rgb / result.a, result.a);
            }
            """;

    private static final String KAWASE_UP = """
            uniform sampler2D inTexture, textureToCheck;
            uniform vec2 halfpixel, offset, iResolution;
            uniform int check;

            void main() {
                vec2 uv = vec2(gl_FragCoord.xy / iResolution);
                vec4 sum = texture(inTexture, uv + vec2(-halfpixel.x * 2.0, 0.0) * offset);
                sum += texture(inTexture, uv + vec2(-halfpixel.x, halfpixel.y) * offset) * 2.0;
                sum += texture(inTexture, uv + vec2(0.0, halfpixel.y * 2.0) * offset);
                sum += texture(inTexture, uv + vec2(halfpixel.x, halfpixel.y) * offset) * 2.0;
                sum += texture(inTexture, uv + vec2(halfpixel.x * 2.0, 0.0) * offset);
                sum += texture(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset) * 2.0;
                sum += texture(inTexture, uv + vec2(0.0, -halfpixel.y * 2.0) * offset);
                sum += texture(inTexture, uv + vec2(-halfpixel.x, -halfpixel.y) * offset) * 2.0;

                fragColor = vec4(sum.rgb / 12.0, mix(1.0, texture(textureToCheck, vTexCoord).a, float(check)));
            }
            """;

    private static final String KAWASE_DOWN = """
            uniform sampler2D inTexture;
            uniform vec2 offset, halfpixel, iResolution;

            void main() {
                vec2 uv = vec2(gl_FragCoord.xy / iResolution);
                vec4 sum = texture(inTexture, vTexCoord) * 4.0;
                sum += texture(inTexture, uv - halfpixel.xy * offset);
                sum += texture(inTexture, uv + halfpixel.xy * offset);
                sum += texture(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);
                sum += texture(inTexture, uv - vec2(halfpixel.x, -halfpixel.y) * offset);
                fragColor = vec4(sum.rgb * .125, 1.0);
            }
            """;

    private static final String GRADIENT_MASK = """
            uniform vec2 location, rectSize;
            uniform sampler2D tex;
            uniform vec3 color1, color2, color3, color4;
            uniform float alpha;

            #define NOISE .5/255.0

            vec3 createGradient(vec2 coords, vec3 color1, vec3 color2, vec3 color3, vec3 color4) {
                vec3 color = mix(mix(color1.rgb, color2.rgb, coords.y), mix(color3.rgb, color4.rgb, coords.y), coords.x);
                color += mix(NOISE, -NOISE, fract(sin(dot(coords.xy, vec2(12.9898, 78.233))) * 43758.5453));
                return color;
            }

            void main() {
                vec2 coords = (gl_FragCoord.xy - location) / rectSize;
                float texColorAlpha = texture(tex, vTexCoord).a;
                fragColor = vec4(createGradient(coords, color1, color2, color3, color4), texColorAlpha * alpha);
            }
            """;

    private static final String MASK = """
            uniform vec2 location, rectSize;
            uniform sampler2D u_texture, u_texture2;

            void main() {
                float texColorAlpha = texture(u_texture, vTexCoord).a;
                vec3 tex2Color = texture(u_texture2, vTexCoord).rgb;
                fragColor = vec4(tex2Color, texColorAlpha);
            }
            """;

    private static final String GRADIENT = """
            uniform vec2 location, rectSize;
            uniform vec4 color1, color2, color3, color4;

            #define NOISE .5/255.0

            vec4 createGradient(vec2 coords, vec4 color1, vec4 color2, vec4 color3, vec4 color4) {
                vec4 color = mix(mix(color1, color2, coords.y), mix(color3, color4, coords.y), coords.x);
                color += mix(NOISE, -NOISE, fract(sin(dot(coords.xy, vec2(12.9898, 78.233))) * 43758.5453));
                return color;
            }

            void main() {
                vec2 coords = (gl_FragCoord.xy - location) / rectSize;
                fragColor = createGradient(coords, color1, color2, color3, color4);
            }
            """;

    private static final String ROUNDED_RECT_GRADIENT = """
            uniform vec2 location, rectSize;
            uniform vec4 color1, color2, color3, color4;
            uniform float radius;

            #define NOISE .5/255.0

            float roundSDF(vec2 p, vec2 b, float r) {
                return length(max(abs(p) - b, 0.0)) - r;
            }

            vec4 createGradient(vec2 coords, vec4 color1, vec4 color2, vec4 color3, vec4 color4) {
                vec4 color = mix(mix(color1, color2, coords.y), mix(color3, color4, coords.y), coords.x);
                color += mix(NOISE, -NOISE, fract(sin(dot(coords.xy, vec2(12.9898, 78.233))) * 43758.5453));
                return color;
            }

            void main() {
                vec2 st = vTexCoord;
                vec2 halfSize = rectSize * .5;

                float smoothedAlpha = (1.0 - smoothstep(0.0, 2., roundSDF(halfSize - (vTexCoord * rectSize), halfSize - radius - 1., radius)));
                vec4 gradient = createGradient(st, color1, color2, color3, color4);
                fragColor = vec4(gradient.rgb, gradient.a * smoothedAlpha);
            }
            """;

    private static final String ROUNDED_RECT = """
            uniform vec2 location, rectSize;
            uniform vec4 color;
            uniform float radius;
            uniform bool blur;

            float roundSDF(vec2 p, vec2 b, float r) {
                return length(max(abs(p) - b, 0.0)) - r;
            }

            void main() {
                vec2 rectHalf = rectSize * .5;
                float smoothedAlpha = (1.0 - smoothstep(0.0, 1.0, roundSDF(rectHalf - (vTexCoord * rectSize), rectHalf - radius - 1., radius))) * color.a;
                fragColor = vec4(color.rgb, smoothedAlpha);
            }
            """;

    private static final Map<String, String> BUILTIN = new HashMap<>();

    static {
        BUILTIN.put("kawaseUpGlow", KAWASE_UP_GLOW);
        BUILTIN.put("glow", GLOW);
        BUILTIN.put("chams", CHAMS);
        BUILTIN.put("roundRectTexture", ROUND_RECT_TEXTURE);
        BUILTIN.put("roundRectOutline", ROUND_RECT_OUTLINE);
        BUILTIN.put("roundRectOutlineGradient", ROUND_RECT_OUTLINE_GRADIENT);
        BUILTIN.put("kawaseUpBloom", KAWASE_UP_BLOOM);
        BUILTIN.put("kawaseDownBloom", KAWASE_DOWN_BLOOM);
        BUILTIN.put("kawaseUp", KAWASE_UP);
        BUILTIN.put("kawaseDown", KAWASE_DOWN);
        BUILTIN.put("gradientMask", GRADIENT_MASK);
        BUILTIN.put("mask", MASK);
        BUILTIN.put("gradient", GRADIENT);
        BUILTIN.put("roundedRectGradient", ROUNDED_RECT_GRADIENT);
        BUILTIN.put("roundedRect", ROUNDED_RECT);
    }

    private static int quadVao = 0;
    private static int quadVbo = 0;
    private static final float[] quadData = new float[16];
    private static final float[] projectionData = new float[16];

    private final int programID;
    private final Map<String, Integer> uniformCache = new HashMap<>();
    private int previousProgram = 0;

    public ShaderUtil(String fragmentShaderLoc, String vertexShaderLoc) {
        String fragmentSource = BUILTIN.get(fragmentShaderLoc);
        if (fragmentSource != null) {
            fragmentSource = FRAGMENT_HEADER + fragmentSource;
        } else {
            fragmentSource = readResource(fragmentShaderLoc);
            if (!fragmentSource.contains("#version")) {
                fragmentSource = FRAGMENT_HEADER + fragmentSource;
            }
        }

        String vertexSource = vertexShaderLoc == null ? DEFAULT_VERTEX : readResource(vertexShaderLoc);

        this.programID = createProgram(fragmentSource, vertexSource);
    }

    public ShaderUtil(String fragmentShaderSrc, boolean isSource) {
        String fragmentSource = fragmentShaderSrc;
        if (!fragmentSource.contains("#version")) {
            fragmentSource = FRAGMENT_HEADER + fragmentSource;
        }
        this.programID = createProgram(fragmentSource, DEFAULT_VERTEX);
    }

    public ShaderUtil(String fragmentShaderLoc) {
        this(fragmentShaderLoc, (String) null);
    }

    private static int createProgram(String fragmentSource, String vertexSource) {
        int program = glCreateProgram();
        int fragmentShaderID = createShader(fragmentSource, GL_FRAGMENT_SHADER);
        int vertexShaderID = createShader(vertexSource, GL_VERTEX_SHADER);

        glAttachShader(program, fragmentShaderID);
        glAttachShader(program, vertexShaderID);
        glLinkProgram(program);

        int status = glGetProgrami(program, GL_LINK_STATUS);
        glDeleteShader(fragmentShaderID);
        glDeleteShader(vertexShaderID);

        if (status == 0) {
            System.out.println(glGetProgramInfoLog(program, 4096));
            throw new IllegalStateException("Shader failed to link!");
        }
        return program;
    }

    private static int createShader(String source, int shaderType) {
        int shader = glCreateShader(shaderType);
        glShaderSource(shader, source);
        glCompileShader(shader);

        if (glGetShaderi(shader, GL_COMPILE_STATUS) == 0) {
            System.out.println(glGetShaderInfoLog(shader, 4096));
            throw new IllegalStateException(String.format("Shader (%s) failed to compile!", shaderType));
        }
        return shader;
    }

    private static String readResource(String path) {
        String normalized = path.startsWith("/") ? path : "/" + path;
        try (InputStream stream = ShaderUtil.class.getResourceAsStream(normalized)) {
            if (stream == null) {
                throw new IllegalStateException("Shader resource not found: " + path);
            }
            return readInputStream(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read shader resource: " + path, e);
        }
    }

    public static String readInputStream(InputStream inputStream) {
        StringBuilder stringBuilder = new StringBuilder();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                stringBuilder.append(line).append('\n');
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stringBuilder.toString();
    }

    public void init() {
        previousProgram = glGetInteger(GL_CURRENT_PROGRAM);
        glUseProgram(programID);

        Window window = Minecraft.getInstance().getWindow();
        float width = window.getGuiScaledWidth();
        float height = window.getGuiScaledHeight();

        projectionData[0] = 2f / width;
        projectionData[1] = 0;
        projectionData[2] = 0;
        projectionData[3] = 0;
        projectionData[4] = 0;
        projectionData[5] = -2f / height;
        projectionData[6] = 0;
        projectionData[7] = 0;
        projectionData[8] = 0;
        projectionData[9] = 0;
        projectionData[10] = -1;
        projectionData[11] = 0;
        projectionData[12] = -1;
        projectionData[13] = 1;
        projectionData[14] = 0;
        projectionData[15] = 1;

        glUniformMatrix4fv(getUniform("projection"), false, projectionData);
    }

    public void unload() {
        glUseProgram(previousProgram);
    }

    public int getUniform(String name) {
        Integer cached = uniformCache.get(name);
        if (cached != null) {
            return cached;
        }
        int location = glGetUniformLocation(programID, name);
        uniformCache.put(name, location);
        return location;
    }

    public void setUniformf(String name, float... args) {
        int loc = getUniform(name);
        switch (args.length) {
            case 1:
                glUniform1f(loc, args[0]);
                break;
            case 2:
                glUniform2f(loc, args[0], args[1]);
                break;
            case 3:
                glUniform3f(loc, args[0], args[1], args[2]);
                break;
            case 4:
                glUniform4f(loc, args[0], args[1], args[2], args[3]);
                break;
        }
    }

    public void setUniformi(String name, int... args) {
        int loc = getUniform(name);
        if (args.length > 1) glUniform2i(loc, args[0], args[1]);
        else glUniform1i(loc, args[0]);
    }

    public void setUniformArray(String name, float[] values) {
        glUniform1fv(getUniform(name), values);
    }

    public void setUniformColor(String name, Color color) {
        setUniformf(name, color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
    }

    public void setUniformColor(String name, Color color, float alphaMultiplier) {
        setUniformf(name, color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f * alphaMultiplier);
    }

    public void setUniformColor3(String name, Color color) {
        setUniformf(name, color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f);
    }

    public void setupRect(float x, float y, float width, float height) {
        Window window = Minecraft.getInstance().getWindow();
        float scale = (float) window.getGuiScale();
        setUniformf("location", x * scale, (window.getHeight() - (height * scale)) - (y * scale));
        setUniformf("rectSize", width * scale, height * scale);
    }

    private static void ensureQuad() {
        if (quadVao != 0) {
            return;
        }

        int previousVao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
        int previousBuffer = glGetInteger(GL_ARRAY_BUFFER_BINDING);

        quadVao = glGenVertexArrays();
        quadVbo = glGenBuffers();

        glBindVertexArray(quadVao);
        glBindBuffer(GL_ARRAY_BUFFER, quadVbo);
        glBufferData(GL_ARRAY_BUFFER, 16L * Float.BYTES, GL_DYNAMIC_DRAW);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 4 * Float.BYTES, 0L);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 4 * Float.BYTES, 2L * Float.BYTES);
        glEnableVertexAttribArray(1);

        glBindVertexArray(previousVao);
        glBindBuffer(GL_ARRAY_BUFFER, previousBuffer);
    }

    private static void drawQuad(float x, float y, float width, float height, boolean flipV) {
        ensureQuad();

        float top = flipV ? 1f : 0f;
        float bottom = flipV ? 0f : 1f;

        quadData[0] = x;
        quadData[1] = y;
        quadData[2] = 0;
        quadData[3] = top;

        quadData[4] = x;
        quadData[5] = y + height;
        quadData[6] = 0;
        quadData[7] = bottom;

        quadData[8] = x + width;
        quadData[9] = y + height;
        quadData[10] = 1;
        quadData[11] = bottom;

        quadData[12] = x + width;
        quadData[13] = y;
        quadData[14] = 1;
        quadData[15] = top;

        int previousVao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
        int previousBuffer = glGetInteger(GL_ARRAY_BUFFER_BINDING);

        glBindVertexArray(quadVao);
        glBindBuffer(GL_ARRAY_BUFFER, quadVbo);
        glBufferSubData(GL_ARRAY_BUFFER, 0L, quadData);
        glDrawArrays(GL_TRIANGLE_FAN, 0, 4);

        glBindVertexArray(previousVao);
        glBindBuffer(GL_ARRAY_BUFFER, previousBuffer);
    }

    public static void drawQuads(float x, float y, float width, float height) {
        drawQuad(x, y, width, height, false);
    }

    public static void drawQuads() {
        Window window = Minecraft.getInstance().getWindow();
        drawQuad(0, 0, window.getGuiScaledWidth(), window.getGuiScaledHeight(), true);
    }

    public static void drawQuads(float width, float height) {
        drawQuad(0, 0, width, height, true);
    }
}