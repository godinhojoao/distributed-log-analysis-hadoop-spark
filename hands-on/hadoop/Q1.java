import java.io.IOException;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.*;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;

// Q1 - total accesses. Map: ("total", 1). Combiner: partial sum. ONE reducer: final sum.
// Everything goes to a single reducer - fine, the result is a single number and the
// combiner already reduces each map task's output to one record.
public class Q1 {
    private static final Text TOTAL = new Text("total");

    public static class TotalMapper extends Mapper<LongWritable, Text, Text, LongWritable> {
        private static final LongWritable ONE = new LongWritable(1);

        protected void map(LongWritable k, Text line, Context ctx) throws IOException, InterruptedException {
            String s = line.toString();
            if (s.isEmpty() || s.startsWith("timestamp")) return; // skip header
            ctx.write(TOTAL, ONE);
        }
    }

    public static class Sum extends Reducer<Text, LongWritable, Text, LongWritable> {
        protected void reduce(Text k, Iterable<LongWritable> vs, Context ctx) throws IOException, InterruptedException {
            long n = 0;
            for (LongWritable v : vs) n += v.get();
            ctx.write(k, new LongWritable(n));
        }
    }

    // same sum, but writes only the number (output file: "100")
    public static class Total extends Reducer<Text, LongWritable, NullWritable, LongWritable> {
        protected void reduce(Text k, Iterable<LongWritable> vs, Context ctx) throws IOException, InterruptedException {
            long n = 0;
            for (LongWritable v : vs) n += v.get();
            ctx.write(NullWritable.get(), new LongWritable(n));
        }
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        String[] a = new GenericOptionsParser(conf, args).getRemainingArgs();
        Job job = Job.getInstance(conf, "Q1");
        job.setJarByClass(Q1.class);
        job.setMapperClass(TotalMapper.class);
        job.setCombinerClass(Sum.class);
        job.setReducerClass(Total.class);
        job.setNumReduceTasks(1);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(LongWritable.class);
        job.setOutputKeyClass(NullWritable.class);
        job.setOutputValueClass(LongWritable.class);
        FileInputFormat.addInputPath(job, new Path(a[0]));
        FileOutputFormat.setOutputPath(job, new Path(a[1]));
        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}
