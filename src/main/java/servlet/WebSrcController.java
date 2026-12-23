package servlet;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.Collection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.json.simple.JSONArray;

import WebCrawler.WebCrawlerManager;
import WebCrawler.WebCrawlerNode;
import resources.InvertedIndex;

/**
 * Servlet implementation class FirstEntry
 */
@WebServlet(urlPatterns = "/WebSrcController", loadOnStartup = 1)
public class WebSrcController extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
	
	private static final String CRAWLER_NODES_FILE = "/WEB-INF/LinkedList-luis.ser";
	
	// Inverted Index for Web Search
	InvertedIndex invertedIndexEngine;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public WebSrcController() {
		super();
	}

	
    /**
     *  simply creates or loads some data that will be used throughout the life of the servlet
     * 
     */
    @Override
    @SuppressWarnings("unchecked")
    public void init() throws ServletException {
		try (InputStream data = getServletContext().getResourceAsStream(CRAWLER_NODES_FILE)) {
			if (data == null) {
				throw new ServletException("Missing bundled crawler data: " + CRAWLER_NODES_FILE);
			}
			try (ObjectInputStream nodes = new ObjectInputStream(data)) {
				invertedIndexEngine = new InvertedIndex();
				invertedIndexEngine.updatedloadData((Collection<WebCrawlerNode>) nodes.readObject());
			}
		} catch (ClassNotFoundException | IOException e) {
			throw new ServletException("Could not load bundled crawler data: " + CRAWLER_NODES_FILE, e);
		}
    }
	
	
	
	
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setContentType("text/html");
		
		// TO check if InvertedIndex was instantiated 
		if (invertedIndexEngine != null) {
			System.out.println("### DEBUG => Inverted Index loaded and instantianted");
		} else {
			System.out.println("### DEBUG => Inverted Index IS NULL");
		}

		if (request.getParameter("act") != null) {
			String actValue = request.getParameter("act");
			System.out.println("### DEBUG => ACT = " + actValue);
			if (actValue.equals("prefix")) {
				if (request.getParameter("prefix") != null) {
					String prefixValue = request.getParameter("prefix");
					System.out.println("### DEBUG Prefix = " + prefixValue.length());
					if (prefixValue.length() != 0) {
						JSONArray obj = new JSONArray();
						if (invertedIndexEngine.guessWord(prefixValue) != null) {
							for (String s : invertedIndexEngine.guessWord(prefixValue)) {
								obj.add(s);
							}
							System.out.println("Returnung " + invertedIndexEngine.guessWord(prefixValue));
						}
						response.getWriter().print(obj);
					}
				}
			} else if (actValue.equals("getTopUrl")) {
				System.out.println("### DEBUG => ACT = " + actValue);
				String prefixValue = request.getParameter("prefix");
				System.out.println("### DEBUG prefix = " + prefixValue);
				if (prefixValue != null) {
					System.out.println("### DEBUG prefix = " + prefixValue.length());
					if (prefixValue.length() != 0) {
						ArrayList<String> e = new ArrayList<String>();
						JSONArray obj = new JSONArray();
						if (invertedIndexEngine.getTopUrls(prefixValue) != null) {
							int i = 0;
							for (String s : invertedIndexEngine.getTopUrls(prefixValue)) {
								if (s != null) {
									System.out.println("### DEBUG => getTopUrl = " + i + " => " + s);
									i++;
									obj.add(s);
								}
							}
						}
						response.getWriter().print(obj);
					}
				}
			} else if (actValue.equals("getCorWord")) {
				System.out.println("### DEBUG => ACT = " + actValue);
				String prefixValue = request.getParameter("prefix");
				System.out.println("### DEBUG prefix = " + prefixValue.length());
				if (prefixValue != null) {
					if (prefixValue.length() != 0) {
						ArrayList<String> e = new ArrayList<String>();
						JSONArray obj = new JSONArray();
						if (invertedIndexEngine.findCorrection(prefixValue) != null) {
							for (String s : invertedIndexEngine.findCorrection(prefixValue)) {
								if (s != null) {
									obj.add(s);
								}
							}
						}
						response.getWriter().print(obj);
					}
				}
			}
		}
		response.getWriter().print("");
	}	
	

	
	public static void main (String[] args) {
		Collection<WebCrawlerNode> nodesSaved = null;
		try {
			System.out.println("### DEBUG - Servlet Initialization ###");
			System.out.println("### DEBUG - Will try to load WebCrawler Serialized file.");
			nodesSaved = (Collection<WebCrawlerNode>)WebCrawlerManager.loadSerializedObject("luis", "LinkedList");
			System.out.println("### DEBUG - WebCrawler Serialized file loaded Successfully");			
			System.out.println("### DEBUG - Will instantiate INVERTED INDEX Search Structure");
			InvertedIndex invertedIndexEngine = new InvertedIndex();
			System.out.println("### DEBUG - INVERTED INDEX Search Structure Instantiated");
			invertedIndexEngine.updatedloadData(nodesSaved);
			System.out.println("### DEBUG - INVERTED INDEX Will be saved to file");
			WebCrawlerManager.saveSerializableObject("InvertedIdxIluisRueda", invertedIndexEngine);			
			System.out.println("### DEBUG - INVERTED INDEX saved to file");			
		} catch (ClassNotFoundException | IOException e) {
			e.printStackTrace();
		}		
	}
	

}
